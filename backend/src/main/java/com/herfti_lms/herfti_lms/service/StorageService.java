package com.herfti_lms.herfti_lms.service;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

/**
 * Simple abstraction so we can swap storage backends (local filesystem, cloud storage, etc.).
 */
public interface StorageService {
    /**
     * Store the file inside the logical folder and return a path relative to the configured root
     * (e.g. "videos/abc123.mp4" or "thumbnails/img.png").  The controller / client can prepend
     * "/uploads/" when constructing a public URL (served by {@link org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry}).
     */
    String uploadFile(MultipartFile file, String folder) throws IOException;
}
