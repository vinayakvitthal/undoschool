package com.undoschool.booking.api.dto;

import java.time.Instant;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        UUID parentId,
        Instant bookedAt,
        OfferingResponse offering
) {
}
