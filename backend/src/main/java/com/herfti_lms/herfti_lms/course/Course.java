package com.herfti_lms.herfti_lms.course;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private CourseLevel level;

    @Enumerated(EnumType.STRING)
    private CourseCategory category;

    @Column(name = "materials_url")
    private String materialsUrl;

    @Column(name = "thumbnail_path")
    private String thumbnailPath; // relative path under uploads (e.g. thumbnails/uuid.png)

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @JsonIgnore
    private List<CourseSection> sections = new ArrayList<>();

    public Course() {}

    public Course(String title, String description, CourseLevel level, CourseCategory category, String materialsUrl, String thumbnailPath) {
        this.title = title;
        this.description = description;
        this.level = level;
        this.category = category;
        this.materialsUrl = materialsUrl;
        this.thumbnailPath = thumbnailPath;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getCourseId() { return courseId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public CourseLevel getLevel() { return level; }
    public CourseCategory getCategory() { return category; }
    public String getMaterialsUrl() { return materialsUrl; }
    public String getThumbnailPath() { return thumbnailPath; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<CourseSection> getSections() { return sections; }

    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setLevel(CourseLevel level) { this.level = level; }
    public void setCategory(CourseCategory category) { this.category = category; }
    public void setMaterialsUrl(String materialsUrl) { this.materialsUrl = materialsUrl; }
    public void setThumbnailPath(String thumbnailPath) { this.thumbnailPath = thumbnailPath; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public void setSections(List<CourseSection> sections) { this.sections = sections; }
}
