package com.undoschool.booking.repository;

import com.undoschool.booking.domain.Booking;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    boolean existsByParentIdAndOfferingId(UUID parentId, UUID offeringId);

    Optional<Booking> findByParentIdAndOfferingId(UUID parentId, UUID offeringId);

    @EntityGraph(attributePaths = {"offering", "offering.course"})
    List<Booking> findByParentIdOrderByBookedAtDesc(UUID parentId);
}
