package com.undoschool.booking.repository;

import com.undoschool.booking.domain.Offering;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OfferingRepository extends JpaRepository<Offering, UUID> {

    @EntityGraph(attributePaths = "course")
    List<Offering> findByTeacherIdOrderByCreatedAtDesc(UUID teacherId);

    @EntityGraph(attributePaths = "course")
    @Query("""
            select o from Offering o
            where o.bookedCount < o.capacity
              and exists (select s from ClassSession s where s.offering = o)
            order by o.createdAt desc
            """)
    List<Offering> findAvailable();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Offering o where o.id = :id")
    Optional<Offering> findByIdForUpdate(@Param("id") UUID id);
}
