package com.herfti_lms.herfti_lms.progress;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.herfti_lms.herfti_lms.course.Course;
import com.herfti_lms.herfti_lms.student.Student;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "student_course_enrollments", uniqueConstraints = {
        @UniqueConstraint(name = "uk_enrollment_student_course", columnNames = {"student_id", "course_id"})
})
public class StudentCourseEnrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @JsonIgnore
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    @JsonIgnore
    private Course course;

    @Column(nullable = false)
    private Integer totalVideos = 0;

    @Column(nullable = false)
    private Integer completedVideos = 0;

    @Column(nullable = false)
    private Double progressPercent = 0.0; // 0..100

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    private Instant startedAt; // first activity time

    private Instant lastActivityAt; // last update from any video in course

    public StudentCourseEnrollment() {}

    public StudentCourseEnrollment(Student student, Course course) {
        this.student = student;
        this.course = course;
    }

    @PreUpdate
    public void preUpdate() { this.updatedAt = Instant.now(); }

    @PrePersist
    public void prePersist() { this.updatedAt = this.createdAt; }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public Integer getTotalVideos() { return totalVideos; }
    public Integer getCompletedVideos() { return completedVideos; }
    public Double getProgressPercent() { return progressPercent; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getLastActivityAt() { return lastActivityAt; }

    public void setId(Long id) { this.id = id; }
    public void setStudent(Student student) { this.student = student; }
    public void setCourse(Course course) { this.course = course; }
    public void setTotalVideos(Integer totalVideos) { this.totalVideos = totalVideos; }
    public void setCompletedVideos(Integer completedVideos) { this.completedVideos = completedVideos; }
    public void setProgressPercent(Double progressPercent) { this.progressPercent = progressPercent; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public void setLastActivityAt(Instant lastActivityAt) { this.lastActivityAt = lastActivityAt; }
}
