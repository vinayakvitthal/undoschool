package com.undoschool.booking.repository;

import com.undoschool.booking.domain.ParentSessionLock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ParentSessionLockRepository extends JpaRepository<ParentSessionLock, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select l from ParentSessionLock l
            where l.parentId = :parentId
              and exists (
                  select s from ClassSession s
                  where s.offering.id = :offeringId
                    and l.startTime < s.endTime
                    and l.endTime > s.startTime
              )
            """)
    List<ParentSessionLock> findOverlapsForUpdate(@Param("parentId") UUID parentId,
                                                  @Param("offeringId") UUID offeringId);
}
