package com.undoschool.booking.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID parentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "offering_id")
    private Offering offering;

    @Column(nullable = false)
    private Instant bookedAt;

    protected Booking() {
    }

    public Booking(UUID parentId, Offering offering) {
        this.id = UUID.randomUUID();
        this.parentId = parentId;
        this.offering = offering;
        this.bookedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getParentId() {
        return parentId;
    }

    public Offering getOffering() {
        return offering;
    }

    public Instant getBookedAt() {
        return bookedAt;
    }
}
