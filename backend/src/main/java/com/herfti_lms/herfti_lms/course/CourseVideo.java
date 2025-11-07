package com.herfti_lms.herfti_lms.course;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.Instant;

@Entity
@Table(name = "course_videos")
public class CourseVideo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    @JsonIgnore
    private Course course; // denormalized for faster queries

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", nullable = false)
    @JsonIgnore
    private CourseSection section;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private int orderIndex; // ordering within its section

    @Column(name = "video_path", nullable = false)
    private String videoPath; // relative path under uploads root (e.g. videos/uuid.mp4)

    private Integer durationSeconds; // optional, can be set later after processing

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public CourseVideo() {}

    public CourseVideo(Course course, CourseSection section, String title, String description, int orderIndex, String videoPath) {
        this.course = course;
        this.section = section;
        this.title = title;
        this.description = description;
        this.orderIndex = orderIndex;
        this.videoPath = videoPath;
    }

    @PreUpdate
    public void preUpdate() { this.updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public Course getCourse() { return course; }
    public CourseSection getSection() { return section; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getOrderIndex() { return orderIndex; }
    public String getVideoPath() { return videoPath; }
    public Integer getDurationSeconds() { return durationSeconds; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setCourse(Course course) { this.course = course; }
    public void setSection(CourseSection section) { this.section = section; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }
    public void setVideoPath(String videoPath) { this.videoPath = videoPath; }
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}