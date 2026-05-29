package com.undoschool.booking.service;

import com.undoschool.booking.api.dto.BookingResponse;
import com.undoschool.booking.api.dto.OfferingResponse;
import com.undoschool.booking.domain.Booking;
import com.undoschool.booking.domain.ClassSession;
import com.undoschool.booking.domain.Offering;
import com.undoschool.booking.domain.ParentSessionLock;
import com.undoschool.booking.repository.BookingRepository;
import com.undoschool.booking.repository.ClassSessionRepository;
import com.undoschool.booking.repository.OfferingRepository;
import com.undoschool.booking.repository.ParentBookingGuardRepository;
import com.undoschool.booking.repository.ParentSessionLockRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class ParentService {

    private final OfferingRepository offeringRepository;
    private final ClassSessionRepository sessionRepository;
    private final BookingRepository bookingRepository;
    private final ParentSessionLockRepository lockRepository;
    private final ParentBookingGuardRepository guardRepository;
    private final ParentGuardService parentGuardService;
    private final TimezoneSupport timezoneSupport;
    private final ScheduleMapper mapper;

    public ParentService(OfferingRepository offeringRepository,
                         ClassSessionRepository sessionRepository,
                         BookingRepository bookingRepository,
                         ParentSessionLockRepository lockRepository,
                         ParentBookingGuardRepository guardRepository,
                         ParentGuardService parentGuardService,
                         TimezoneSupport timezoneSupport,
                         ScheduleMapper mapper) {
        this.offeringRepository = offeringRepository;
        this.sessionRepository = sessionRepository;
        this.bookingRepository = bookingRepository;
        this.lockRepository = lockRepository;
        this.guardRepository = guardRepository;
        this.parentGuardService = parentGuardService;
        this.timezoneSupport = timezoneSupport;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<OfferingResponse> getAvailableOfferings(String timezone) {
        ZoneId viewerZone = timezoneSupport.parse(timezone);
        return offeringRepository.findAvailable()
                .stream()
                .map(offering -> mapper.toOfferingResponse(offering, viewerZone))
                .toList();
    }

    @Transactional
    public BookingResponse bookOffering(UUID offeringId, UUID parentId, String timezone) {
        ZoneId viewerZone = timezoneSupport.parse(timezone);
        ensureParentGuard(parentId);

        Offering offering = offeringRepository.findByIdForUpdate(offeringId)
                .orElseThrow(() -> new NotFoundException("Offering not found: " + offeringId));
        if (offering.getBookedCount() >= offering.getCapacity()) {
            throw new BookingConflictException("Offering is full");
        }
        List<ClassSession> sessions = sessionRepository.findByOfferingIdOrderByStartTime(offeringId);
        if (sessions.isEmpty()) {
            throw new BookingConflictException("Offering has no sessions to book");
        }
        if (bookingRepository.existsByParentIdAndOfferingId(parentId, offeringId)) {
            throw new BookingConflictException("Parent has already booked this offering");
        }
        if (!lockRepository.findOverlapsForUpdate(parentId, offeringId).isEmpty()) {
            throw new BookingConflictException("Offering overlaps with an existing booking");
        }

        offering.reserveSeat();
        Booking booking = bookingRepository.save(new Booking(parentId, offering));
        List<ParentSessionLock> locks = sessions.stream()
                .map(session -> new ParentSessionLock(booking, session))
                .toList();
        lockRepository.saveAll(locks);
        return mapper.toBookingResponse(booking, viewerZone);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookings(UUID parentId, String timezone) {
        ZoneId viewerZone = timezoneSupport.parse(timezone);
        return bookingRepository.findByParentIdOrderByBookedAtDesc(parentId)
                .stream()
                .map(booking -> mapper.toBookingResponse(booking, viewerZone))
                .toList();
    }

    private void ensureParentGuard(UUID parentId) {
        try {
            parentGuardService.createIfMissing(parentId);
        } catch (DataIntegrityViolationException ignored) {
            // Another concurrent transaction created the guard row first.
        }
        guardRepository.findByParentIdForUpdate(parentId)
                .orElseThrow(() -> new IllegalStateException("Could not lock parent booking guard"));
    }
}
