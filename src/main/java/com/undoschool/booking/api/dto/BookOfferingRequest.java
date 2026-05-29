package com.undoschool.booking.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record BookOfferingRequest(@NotNull UUID parentId) {
}
