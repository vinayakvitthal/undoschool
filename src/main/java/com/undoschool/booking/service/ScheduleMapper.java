package com.undoschool.booking.service;

import com.undoschool.booking.api.dto.BookingResponse;
import com.undoschool.booking.api.dto.OfferingResponse;
import com.undoschool.booking.api.dto.SessionResponse;
import com.undoschool.booking.domain.Booking;
import com.undoschool.booking.domain.ClassSession;
import com.undoschool.booking.domain.Offering;
import com.undoschool.booking.repository.ClassSessionRepository;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.util.List;

@Component
public class ScheduleMapper {

    private final ClassSessionRepository sessionRepository;

    public ScheduleMapper(ClassSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public OfferingResponse toOfferingResponse(Offering offering, ZoneId viewerZone) {
        List<SessionResponse> sessions = sessionRepository.findByOfferingIdOrderByStartTime(offering.getId())
                .stream()
                .map(session -> toSessionResponse(session, viewerZone))
                .toList();

        return new OfferingResponse(
                offering.getId(),
                offering.getCourse().getId(),
                offering.getCourse().getName(),
                offering.getTeacherId(),
                offering.getTitle(),
                offering.getTeacherTimezone(),
                offering.getCapacity(),
                offering.getBookedCount(),
                sessions
        );
    }

    public BookingResponse toBookingResponse(Booking booking, ZoneId viewerZone) {
        return new BookingResponse(
                booking.getId(),
                booking.getParentId(),
                booking.getBookedAt(),
                toOfferingResponse(booking.getOffering(), viewerZone)
        );
    }

    public SessionResponse toSessionResponse(ClassSession session, ZoneId viewerZone) {
        return new SessionResponse(
                session.getId(),
                session.getOffering().getId(),
                session.getTeacherId(),
                session.getStartTime(),
                session.getEndTime(),
                session.getStartTime().atZone(viewerZone),
                session.getEndTime().atZone(viewerZone)
        );
    }
}
