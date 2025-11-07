package com.herfti_lms.herfti_lms.course;

import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/courses")
public class CourseSectionController {
    private final CourseSectionService sectionService;
    private final CourseVideoRepository videoRepository;
    private final CourseSectionRepository sectionRepository;
    private static final Logger log = LoggerFactory.getLogger(CourseSectionController.class);

    public CourseSectionController(CourseSectionService sectionService, CourseVideoRepository videoRepository, CourseSectionRepository sectionRepository) {
        this.sectionService = sectionService;
        this.videoRepository = videoRepository;
        this.sectionRepository = sectionRepository;
    }

    @GetMapping("/{courseId}/sections")
    public List<Map<String, Object>> list(@PathVariable Long courseId) {
        try {
            List<CourseSection> sections = sectionService.listSections(courseId);
            List<Map<String, Object>> result = new ArrayList<>();
            for (CourseSection s : sections) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", s.getId());
                m.put("title", s.getTitle());
                m.put("orderIndex", s.getOrderIndex());
                m.put("videos", s.getVideos().stream().map(v -> {
                    Map<String, Object> vm = new LinkedHashMap<>();
                    vm.put("id", v.getId());
                    vm.put("title", v.getTitle());
                    vm.put("description", v.getDescription()); // may be null; LinkedHashMap allows null
                    vm.put("orderIndex", v.getOrderIndex());
                    vm.put("videoPath", v.getVideoPath());
                    return vm;
                }).toList());
                result.add(m);
            }
            return result;
        } catch (Exception e) {
            log.error("[SectionsList] Failed to list sections for course {}: {}", courseId, e.getMessage(), e);
            throw e; // let Spring convert to 500 with stack trace in logs
        }
    }

    record CreateSectionRequest(String title) {}

    @PostMapping("/{courseId}/sections")
    public ResponseEntity<?> create(@PathVariable Long courseId, @RequestBody CreateSectionRequest req) {
        if (req.title() == null || req.title().isBlank()) return ResponseEntity.badRequest().body("Title required");
        try {
            return ResponseEntity.ok(sectionService.createSection(courseId, req.title()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    record ReorderRequest(List<Long> orderedIds) {}

    @PostMapping("/{courseId}/sections/reorder")
    public ResponseEntity<?> reorder(@PathVariable Long courseId, @RequestBody ReorderRequest req) {
        sectionService.reorderSections(courseId, req.orderedIds());
        return ResponseEntity.ok().build();
    }

    record RenameRequest(String title) {}

    @PatchMapping("/sections/{sectionId}")
    public ResponseEntity<?> rename(@PathVariable Long sectionId, @RequestBody RenameRequest req) {
        try {
            return ResponseEntity.ok(sectionService.renameSection(sectionId, req.title()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/sections/{sectionId}")
    public ResponseEntity<?> delete(@PathVariable Long sectionId) {
        try {
            sectionService.deleteSection(sectionId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}