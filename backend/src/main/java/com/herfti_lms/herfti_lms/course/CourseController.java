package com.herfti_lms.herfti_lms.course;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public List<Course> list() {
        return courseRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> get(@PathVariable Long id) {
        return courseRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    record CourseRequest(String title, String description, CourseLevel level, CourseCategory category, String materialsUrl, String thumbnailPath) {}

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CourseRequest req) {
        if (req.title() == null || req.title().isBlank()) {
            return ResponseEntity.badRequest().body("Title is required");
        }
    Course c = new Course(req.title(), req.description(), req.level(), req.category(), req.materialsUrl(), req.thumbnailPath());
        Course saved = courseRepository.save(c);
        return ResponseEntity.created(URI.create("/api/courses/" + saved.getCourseId())).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody CourseRequest req) {
        return courseRepository.findById(id).map(existing -> {
            if (req.title() != null && !req.title().isBlank()) existing.setTitle(req.title());
            existing.setDescription(req.description());
            existing.setLevel(req.level());
            existing.setCategory(req.category());
            existing.setMaterialsUrl(req.materialsUrl());
            existing.setThumbnailPath(req.thumbnailPath());
            Course saved = courseRepository.save(existing);
            return ResponseEntity.ok(saved);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!courseRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        courseRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
