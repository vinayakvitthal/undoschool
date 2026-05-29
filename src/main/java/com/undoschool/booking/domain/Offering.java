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
@Table(name = "offerings")
public class Offering {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    @Column(nullable = false)
    private UUID teacherId;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 80)
    private String teacherTimezone;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private int bookedCount;

    @Column(nullable = false)
    private Instant createdAt;

    protected Offering() {
    }

    public Offering(Course course, UUID teacherId, String title, String teacherTimezone, int capacity) {
        this.id = UUID.randomUUID();
        this.course = course;
        this.teacherId = teacherId;
        this.title = title;
        this.teacherTimezone = teacherTimezone;
        this.capacity = capacity;
        this.bookedCount = 0;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Course getCourse() {
        return course;
    }

    public UUID getTeacherId() {
        return teacherId;
    }

    public String getTitle() {
        return title;
    }

    public String getTeacherTimezone() {
        return teacherTimezone;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getBookedCount() {
        return bookedCount;
    }

    public void reserveSeat() {
        if (bookedCount >= capacity) {
            throw new IllegalStateException("Offering is full");
        }
        bookedCount++;
    }
}
