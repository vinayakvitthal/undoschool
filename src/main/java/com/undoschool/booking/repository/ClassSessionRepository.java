package com.undoschool.booking.repository;

import com.undoschool.booking.domain.ClassSession;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ClassSessionRepository extends JpaRepository<ClassSession, UUID> {

    List<ClassSession> findByOfferingIdOrderByStartTime(UUID offeringId);

    @EntityGraph(attributePaths = {"offering", "offering.course"})
    List<ClassSession> findByOfferingTeacherIdAndEndTimeAfterOrderByStartTime(UUID teacherId, Instant after);
}
