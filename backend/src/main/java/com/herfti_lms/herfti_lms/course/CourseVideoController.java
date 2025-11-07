package com.herfti_lms.herfti_lms.course;

import com.herfti_lms.herfti_lms.service.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api")
public class CourseVideoController {
    private final CourseVideoService videoService;
    private final StorageService storageService;
    private static final Logger log = LoggerFactory.getLogger(CourseVideoController.class);

    public CourseVideoController(CourseVideoService videoService, StorageService storageService) {
        this.videoService = videoService;
        this.storageService = storageService;
    }

    record AddVideoResponse(Long id, String title, String description, String path, int orderIndex, Long sectionId) {}

    @PostMapping("/sections/{sectionId}/videos")
    public ResponseEntity<?> addVideo(@PathVariable Long sectionId,
                                      @RequestParam("file") MultipartFile file,
                                      @RequestParam("title") String title,
                                      @RequestParam(value = "description", required = false) String description) {
    log.info("[VideoUpload] sectionId={} title='{}' originalFile='{}' size={} contentType={}", sectionId, title, file.getOriginalFilename(), file.getSize(), file.getContentType());
    if (file.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("video/")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Only video files are allowed"));
        }
        // Basic extension whitelist
        String name = file.getOriginalFilename();
        String ext = null;
        if (name != null) {
            int dot = name.lastIndexOf('.');
            if (dot > -1 && dot < name.length() - 1) ext = name.substring(dot + 1).toLowerCase();
        }
        Set<String> allowed = Set.of("mp4", "webm", "mov", "mkv");
        if (ext == null || !allowed.contains(ext)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid video extension. Allowed: mp4, webm, mov, mkv"));
        }
        long start = System.currentTimeMillis();
        try {
            String relativePath = storageService.uploadFile(file, "videos"); // e.g. videos/uuid.mp4
            CourseVideo video = videoService.addVideo(sectionId, title, description, relativePath);
            long ms = System.currentTimeMillis() - start;
            log.info("[VideoUpload] success videoId={} sectionId={} size={}B elapsedMs={} path={}", video.getId(), sectionId, file.getSize(), ms, relativePath);
            return ResponseEntity.ok(new AddVideoResponse(video.getId(), video.getTitle(), video.getDescription(), video.getVideoPath(), video.getOrderIndex(), video.getSection().getId()));
        } catch (IOException e) {
            log.error("[VideoUpload] io-error sectionId={} msg={}", sectionId, e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Upload failed: " + e.getMessage()));
        } catch (NoSuchElementException e) {
            log.warn("[VideoUpload] not-found sectionId={} message={}", sectionId, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    record ReorderVideosRequest(List<Long> orderedIds) {}

    @PostMapping("/sections/{sectionId}/videos/reorder")
    public ResponseEntity<?> reorder(@PathVariable Long sectionId, @RequestBody ReorderVideosRequest req) {
        videoService.reorderVideos(sectionId, req.orderedIds());
        return ResponseEntity.ok().build();
    }

    record MoveRequest(Long targetSectionId, Integer targetPosition) {}

    @PatchMapping("/videos/{videoId}/move")
    public ResponseEntity<?> move(@PathVariable Long videoId, @RequestBody MoveRequest req) {
        try {
            CourseVideo v = videoService.moveVideo(videoId, req.targetSectionId(), req.targetPosition());
            return ResponseEntity.ok(Map.of(
                    "id", v.getId(),
                    "sectionId", v.getSection().getId(),
                    "orderIndex", v.getOrderIndex()
            ));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    record UpdateVideoRequest(String title, String description) {}

    @PatchMapping("/videos/{videoId}")
    public ResponseEntity<?> update(@PathVariable Long videoId, @RequestBody UpdateVideoRequest req) {
        try {
            CourseVideo video = videoService.updateVideo(videoId, req.title(), req.description());
            log.info("[VideoUpdate] videoId={} newTitle='{}' descLength={} updatedAt={} ", video.getId(), video.getTitle(), video.getDescription()==null?0:video.getDescription().length(), video.getUpdatedAt());
            return ResponseEntity.ok(Map.of(
                    "id", video.getId(),
                    "title", video.getTitle(),
                    "description", video.getDescription(),
                    "orderIndex", video.getOrderIndex(),
                    "videoPath", video.getVideoPath(),
                    "sectionId", video.getSection().getId()
            ));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/videos/{videoId}")
    public ResponseEntity<?> delete(@PathVariable Long videoId) {
        try {
            videoService.deleteVideo(videoId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}