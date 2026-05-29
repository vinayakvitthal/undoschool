package com.undoschool.booking.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateOfferingRequest(
        @NotNull UUID teacherId,
        @NotBlank String courseName,
        String courseDescription,
        @NotBlank String title,
        @NotBlank String teacherTimezone,
        @Min(1) int capacity
) {
}
