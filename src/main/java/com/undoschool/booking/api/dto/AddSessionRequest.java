package com.undoschool.booking.api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AddSessionRequest(
        @NotNull LocalDateTime startLocal,
        @NotNull LocalDateTime endLocal
) {
}
