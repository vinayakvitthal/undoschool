package com.undoschool.booking;

import com.undoschool.booking.api.dto.AddSessionRequest;
import com.undoschool.booking.api.dto.BookingResponse;
import com.undoschool.booking.api.dto.CreateOfferingRequest;
import com.undoschool.booking.api.dto.OfferingResponse;
import com.undoschool.booking.service.BookingConflictException;
import com.undoschool.booking.service.ParentService;
import com.undoschool.booking.service.TeacherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class ParentServiceIntegrationTest {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private ParentService parentService;

    @Test
    void bookingLocksAllSessionsAndRejectsAnyOverlap() {
        UUID teacherId = UUID.randomUUID();
        UUID parentId = UUID.randomUUID();
        OfferingResponse minecraft = offering(teacherId, "Minecraft Coding", 4);
        teacherService.addSession(minecraft.id(), session("2026-06-07T17:00:00", "2026-06-07T18:00:00"));
        teacherService.addSession(minecraft.id(), session("2026-06-14T17:00:00", "2026-06-14T18:00:00"));

        OfferingResponse roblox = offering(teacherId, "Roblox Game Design", 4);
        teacherService.addSession(roblox.id(), session("2026-06-14T17:30:00", "2026-06-14T18:30:00"));

        parentService.bookOffering(minecraft.id(), parentId, "Asia/Kolkata");

        assertThatThrownBy(() -> parentService.bookOffering(roblox.id(), parentId, "Asia/Kolkata"))
                .isInstanceOf(BookingConflictException.class)
                .hasMessageContaining("overlaps");
    }

    @Test
    void sessionsAreReturnedInParentTimezone() {
        UUID teacherId = UUID.randomUUID();
        OfferingResponse offering = offering(teacherId, "Python Coding", 5);
        teacherService.addSession(offering.id(), session("2026-06-07T18:00:00", "2026-06-07T19:00:00"));

        List<OfferingResponse> available = parentService.getAvailableOfferings("America/New_York");

        OfferingResponse response = available.stream()
                .filter(item -> item.id().equals(offering.id()))
                .findFirst()
                .orElseThrow();
        assertThat(response.sessions()).hasSize(1);
        assertThat(response.sessions().get(0).startLocal().toLocalTime().toString()).isEqualTo("08:30");
        assertThat(response.sessions().get(0).startLocal().getZone().getId()).isEqualTo("America/New_York");
    }

    @Test
    void concurrentBookingsCannotOversellOfferingCapacity() throws Exception {
        UUID teacherId = UUID.randomUUID();
        OfferingResponse offering = offering(teacherId, "Public Speaking", 1);
        teacherService.addSession(offering.id(), session("2026-07-01T17:00:00", "2026-07-01T18:00:00"));

        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<Boolean> task = () -> {
                start.await();
                try {
                    parentService.bookOffering(offering.id(), UUID.randomUUID(), "Asia/Kolkata");
                    return true;
                } catch (BookingConflictException ex) {
                    return false;
                }
            };
            var first = executor.submit(task);
            var second = executor.submit(task);
            start.countDown();

            assertThat(List.of(first.get(), second.get()))
                    .containsExactlyInAnyOrder(true, false);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void duplicateBookingIsRejected() {
        UUID teacherId = UUID.randomUUID();
        UUID parentId = UUID.randomUUID();
        OfferingResponse offering = offering(teacherId, "Art Drawing Class", 3);
        teacherService.addSession(offering.id(), session("2026-08-01T10:00:00", "2026-08-01T11:00:00"));

        BookingResponse first = parentService.bookOffering(offering.id(), parentId, "Asia/Kolkata");

        assertThat(first.id()).isNotNull();
        assertThatThrownBy(() -> parentService.bookOffering(offering.id(), parentId, "Asia/Kolkata"))
                .isInstanceOf(BookingConflictException.class)
                .hasMessageContaining("already booked");
    }

    private OfferingResponse offering(UUID teacherId, String title, int capacity) {
        return teacherService.createOffering(new CreateOfferingRequest(
                teacherId,
                title,
                "Test course",
                title + " Batch",
                "Asia/Kolkata",
                capacity
        ));
    }

    private AddSessionRequest session(String start, String end) {
        return new AddSessionRequest(LocalDateTime.parse(start), LocalDateTime.parse(end));
    }
}
