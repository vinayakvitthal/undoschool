package com.undoschool.booking.api.dto;

import java.util.List;
import java.util.UUID;

public record OfferingResponse(
        UUID id,
        UUID courseId,
        String courseName,
        UUID teacherId,
        String title,
        String teacherTimezone,
        int capacity,
        int bookedCount,
        List<SessionResponse> sessions
) {
}
