package com.herfti_lms.herfti_lms.progress;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.herfti_lms.herfti_lms.course.CourseVideo;
import com.herfti_lms.herfti_lms.student.Student;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "student_video_progress", uniqueConstraints = {
        @UniqueConstraint(name = "uk_progress_student_video", columnNames = {"student_id", "video_id"})
})
public class StudentVideoProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @JsonIgnore
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id", nullable = false)
    @JsonIgnore
    private CourseVideo video;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgressStatus status = ProgressStatus.NOT_STARTED;

    // Last known playback position in seconds
    private Integer lastPositionSec = 0;

    // Aggregate of watched time in seconds, capped by duration
    private Integer watchedSeconds = 0;

    // 0..100 convenience field (derived from watchedSeconds/duration when provided)
    private Double watchedPercent = 0.0;

    private Instant firstStartedAt;
    private Instant completedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public StudentVideoProgress() {}

    public StudentVideoProgress(Student student, CourseVideo video) {
        this.student = student;
        this.video = video;
    }

    @PreUpdate
    public void preUpdate() { this.updatedAt = Instant.now(); }

    @PrePersist
    public void prePersist() { this.updatedAt = this.createdAt; }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public CourseVideo getVideo() { return video; }
    public ProgressStatus getStatus() { return status; }
    public Integer getLastPositionSec() { return lastPositionSec; }
    public Integer getWatchedSeconds() { return watchedSeconds; }
    public Double getWatchedPercent() { return watchedPercent; }
    public Instant getFirstStartedAt() { return firstStartedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setStudent(Student student) { this.student = student; }
    public void setVideo(CourseVideo video) { this.video = video; }
    public void setStatus(ProgressStatus status) { this.status = status; }
    public void setLastPositionSec(Integer lastPositionSec) { this.lastPositionSec = lastPositionSec; }
    public void setWatchedSeconds(Integer watchedSeconds) { this.watchedSeconds = watchedSeconds; }
    public void setWatchedPercent(Double watchedPercent) { this.watchedPercent = watchedPercent; }
    public void setFirstStartedAt(Instant firstStartedAt) { this.firstStartedAt = firstStartedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
