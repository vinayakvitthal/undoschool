package com.undoschool.booking.repository;

import com.undoschool.booking.domain.ParentBookingGuard;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ParentBookingGuardRepository extends JpaRepository<ParentBookingGuard, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from ParentBookingGuard g where g.parentId = :parentId")
    Optional<ParentBookingGuard> findByParentIdForUpdate(@Param("parentId") UUID parentId);
}
