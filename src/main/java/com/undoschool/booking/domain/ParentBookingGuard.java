package com.undoschool.booking.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "parent_booking_guards")
public class ParentBookingGuard {

    @Id
    private UUID parentId;

    @Column(nullable = false)
    private Instant createdAt;

    protected ParentBookingGuard() {
    }

    public ParentBookingGuard(UUID parentId) {
        this.parentId = parentId;
        this.createdAt = Instant.now();
    }

    public UUID getParentId() {
        return parentId;
    }
}
