package com.undoschool.booking.api.dto;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.UUID;

public record SessionResponse(
        UUID id,
        UUID offeringId,
        UUID teacherId,
        Instant startUtc,
        Instant endUtc,
        ZonedDateTime startLocal,
        ZonedDateTime endLocal
) {
}
