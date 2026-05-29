package com.undoschool.booking.service;

import com.undoschool.booking.api.dto.AddSessionRequest;
import com.undoschool.booking.api.dto.CreateOfferingRequest;
import com.undoschool.booking.api.dto.OfferingResponse;
import com.undoschool.booking.api.dto.SessionResponse;
import com.undoschool.booking.domain.ClassSession;
import com.undoschool.booking.domain.Course;
import com.undoschool.booking.domain.Offering;
import com.undoschool.booking.repository.ClassSessionRepository;
import com.undoschool.booking.repository.CourseRepository;
import com.undoschool.booking.repository.OfferingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class TeacherService {

    private final CourseRepository courseRepository;
    private final OfferingRepository offeringRepository;
    private final ClassSessionRepository sessionRepository;
    private final TimezoneSupport timezoneSupport;
    private final ScheduleMapper mapper;

    public TeacherService(CourseRepository courseRepository,
                          OfferingRepository offeringRepository,
                          ClassSessionRepository sessionRepository,
                          TimezoneSupport timezoneSupport,
                          ScheduleMapper mapper) {
        this.courseRepository = courseRepository;
        this.offeringRepository = offeringRepository;
        this.sessionRepository = sessionRepository;
        this.timezoneSupport = timezoneSupport;
        this.mapper = mapper;
    }

    @Transactional
    public OfferingResponse createOffering(CreateOfferingRequest request) {
        ZoneId teacherZone = timezoneSupport.parse(request.teacherTimezone());
        Course course = courseRepository.save(new Course(request.courseName(), request.courseDescription()));
        Offering offering = offeringRepository.save(new Offering(
                course,
                request.teacherId(),
                request.title(),
                teacherZone.getId(),
                request.capacity()
        ));
        return mapper.toOfferingResponse(offering, teacherZone);
    }

    @Transactional
    public SessionResponse addSession(UUID offeringId, AddSessionRequest request) {
        Offering offering = offeringRepository.findById(offeringId)
                .orElseThrow(() -> new NotFoundException("Offering not found: " + offeringId));
        ZoneId teacherZone = timezoneSupport.parse(offering.getTeacherTimezone());
        Instant start = request.startLocal().atZone(teacherZone).toInstant();
        Instant end = request.endLocal().atZone(teacherZone).toInstant();
        if (!start.isBefore(end)) {
            throw new InvalidScheduleException("Session start time must be before end time");
        }
        ClassSession session = sessionRepository.save(new ClassSession(offering, start, end));
        return mapper.toSessionResponse(session, teacherZone);
    }

    @Transactional(readOnly = true)
    public List<OfferingResponse> getTeacherOfferings(UUID teacherId) {
        return offeringRepository.findByTeacherIdOrderByCreatedAtDesc(teacherId)
                .stream()
                .map(offering -> mapper.toOfferingResponse(offering, ZoneId.of(offering.getTeacherTimezone())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> getUpcomingTeacherSessions(UUID teacherId) {
        Instant now = Instant.now();
        return sessionRepository.findByOfferingTeacherIdAndEndTimeAfterOrderByStartTime(teacherId, now)
                .stream()
                .map(session -> mapper.toSessionResponse(session, ZoneId.of(session.getOffering().getTeacherTimezone())))
                .toList();
    }
}
