package com.undoschool.booking.api;

import com.undoschool.booking.api.dto.BookOfferingRequest;
import com.undoschool.booking.api.dto.BookingResponse;
import com.undoschool.booking.api.dto.OfferingResponse;
import com.undoschool.booking.service.ParentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/parents")
public class ParentController {

    private final ParentService parentService;

    public ParentController(ParentService parentService) {
        this.parentService = parentService;
    }

    @GetMapping("/offerings")
    public List<OfferingResponse> getAvailableOfferings(@RequestParam @NotBlank String timezone) {
        return parentService.getAvailableOfferings(timezone);
    }

    @PostMapping("/offerings/{offeringId}/book")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse bookOffering(@PathVariable UUID offeringId,
                                        @RequestParam @NotBlank String timezone,
                                        @Valid @RequestBody BookOfferingRequest request) {
        return parentService.bookOffering(offeringId, request.parentId(), timezone);
    }

    @GetMapping("/{parentId}/bookings")
    public List<BookingResponse> getBookings(@PathVariable UUID parentId,
                                             @RequestParam @NotBlank String timezone) {
        return parentService.getBookings(parentId, timezone);
    }
}
