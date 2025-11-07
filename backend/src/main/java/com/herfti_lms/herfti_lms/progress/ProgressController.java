package com.herfti_lms.herfti_lms.progress;

import com.herfti_lms.herfti_lms.progress.dto.CourseProgressResponse;
import com.herfti_lms.herfti_lms.progress.dto.UpdateVideoProgressRequest;
import com.herfti_lms.herfti_lms.progress.dto.VideoProgressResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {
    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @PatchMapping("/videos/{videoId}")
    public ResponseEntity<VideoProgressResponse> updateVideoProgress(
            @PathVariable Long videoId,
            @RequestBody UpdateVideoProgressRequest req,
            Authentication auth
    ) {
        String email = auth != null ? (String) auth.getPrincipal() : null;
        if (email == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(progressService.upsertVideoProgress(email, videoId, req));
    }

    @GetMapping("/videos/{videoId}")
    public ResponseEntity<VideoProgressResponse> getVideoProgress(
            @PathVariable Long videoId,
            Authentication auth
    ) {
        String email = auth != null ? (String) auth.getPrincipal() : null;
        if (email == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(progressService.getVideoProgress(email, videoId));
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<CourseProgressResponse> getCourseProgress(
            @PathVariable Long courseId,
            Authentication auth
    ) {
        String email = auth != null ? (String) auth.getPrincipal() : null;
        if (email == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(progressService.getCourseProgress(email, courseId));
    }
}
