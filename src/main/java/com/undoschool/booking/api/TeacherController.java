package com.undoschool.booking.api;

import com.undoschool.booking.api.dto.AddSessionRequest;
import com.undoschool.booking.api.dto.CreateOfferingRequest;
import com.undoschool.booking.api.dto.OfferingResponse;
import com.undoschool.booking.api.dto.SessionResponse;
import com.undoschool.booking.service.TeacherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @PostMapping("/offerings")
    @ResponseStatus(HttpStatus.CREATED)
    public OfferingResponse createOffering(@Valid @RequestBody CreateOfferingRequest request) {
        return teacherService.createOffering(request);
    }

    @PostMapping("/offerings/{offeringId}/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse addSession(@PathVariable UUID offeringId,
                                      @Valid @RequestBody AddSessionRequest request) {
        return teacherService.addSession(offeringId, request);
    }

    @GetMapping("/{teacherId}/offerings")
    public List<OfferingResponse> getTeacherOfferings(@PathVariable UUID teacherId) {
        return teacherService.getTeacherOfferings(teacherId);
    }

    @GetMapping("/{teacherId}/sessions/upcoming")
    public List<SessionResponse> getUpcomingSessions(@PathVariable UUID teacherId) {
        return teacherService.getUpcomingTeacherSessions(teacherId);
    }
}
