package com.herfti_lms.herfti_lms.controller;

import com.herfti_lms.herfti_lms.service.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private final StorageService storageService;
    private static final Logger log = LoggerFactory.getLogger(UploadController.class);

    // Conservative whitelist of image extensions for thumbnails. (Exclude svg for security unless sanitized)
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    public UploadController(StorageService storageService) { this.storageService = storageService; }

    /**
     * Upload a file directly to local storage
     */
    @PostMapping("/file")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "uploads") String folder) {
        
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
        }

        try {
            String path = storageService.uploadFile(file, folder);
            return ResponseEntity.ok(Map.of(
                    "path", path,
                    "url", path,  // for backward compatibility
                    "fileName", file.getOriginalFilename(),
                    "size", file.getSize(),
                    "contentType", file.getContentType()
            ));
        } catch (IOException ioe) {
            log.error("IO upload failed: {}", ioe.getMessage(), ioe);
            return ResponseEntity.internalServerError().body(Map.of("error", "Upload failed: " + ioe.getMessage()));
        } catch (Exception ex) {
            log.error("Unexpected upload failure: {}", ex.getMessage(), ex);
            return ResponseEntity.internalServerError().body(Map.of("error", "Unexpected error: " + ex.getMessage()));
        }
    }

    /**
     * Generate a pre-signed URL for client-side upload
     */
    @PostMapping("/presigned-url")
    public ResponseEntity<?> generatePresignedUrl(
            @RequestParam("fileName") String fileName,
            @RequestParam("contentType") String contentType,
            @RequestParam(value = "folder", defaultValue = "uploads") String folder) {
        
        return ResponseEntity.badRequest().body(Map.of("error", "Presigned URLs disabled: local storage in use"));
    }

    /**
     * Generate a presigned URL AND the final public file URL so client can do direct PUT then save URL.
     */
    @PostMapping("/presigned-url-with-target")
    public ResponseEntity<?> generatePresignedUrlWithTarget(
            @RequestParam("fileName") String fileName,
            @RequestParam("contentType") String contentType,
            @RequestParam(value = "folder", defaultValue = "uploads") String folder) {
        log.debug("[presigned-url-with-target] fileName={} folder={} contentType={}", fileName, folder, contentType);
        return ResponseEntity.badRequest().body(Map.of("error", "Presigned URLs disabled: local storage in use"));
    }

    /**
     * Upload course thumbnail
     */
    @PostMapping("/thumbnail")
    public ResponseEntity<?> uploadThumbnail(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Only image files are allowed"));
        }

        // Validate extension
        String originalName = file.getOriginalFilename();
        String ext = null;
        if (originalName != null) {
            int dot = originalName.lastIndexOf('.');
            if (dot > -1 && dot < originalName.length() - 1) {
                ext = originalName.substring(dot + 1).toLowerCase();
            }
        }
        if (ext == null || !ALLOWED_IMAGE_EXTENSIONS.contains(ext)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Invalid image extension. Allowed: " + String.join(", ", ALLOWED_IMAGE_EXTENSIONS)
            ));
        }

        try {
            String path = storageService.uploadFile(file, "thumbnails");
            log.info("[ThumbnailUpload] success path={} size={}", path, file.getSize());
            return ResponseEntity.ok(Map.of(
                    "path", path,
                    "url", path,  // for backward compatibility
                    "fileName", originalName,
                    "size", file.getSize()
            ));
        } catch (IOException e) {
            log.error("[ThumbnailUpload] failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Upload failed: " + e.getMessage()));
        }
    }

    /**
     * Upload course materials
     */
    @PostMapping("/materials")
    public ResponseEntity<?> uploadMaterials(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
        }

        try {
            String path = storageService.uploadFile(file, "materials");
            return ResponseEntity.ok(Map.of(
                    "path", path,
                    "url", path,  // for backward compatibility
                    "fileName", file.getOriginalFilename(),
                    "size", file.getSize()
            ));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Upload failed: " + e.getMessage()));
        }
    }
}