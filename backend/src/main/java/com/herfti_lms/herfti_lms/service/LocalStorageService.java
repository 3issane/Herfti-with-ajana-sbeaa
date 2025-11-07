package com.herfti_lms.herfti_lms.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Stores files locally under a configured root directory and serves them via /uploads/** mapping.
 */
@Service
@ConditionalOnProperty(name = "storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalStorageService.class);

    @Value("${storage.local.root:uploads}")
    private String rootDir;

    @Value("${storage.local.public-base:http://localhost:8080/uploads}")
    private String publicBase; // kept for backward compatibility, not used to build stored value now

    @Override
    public String uploadFile(MultipartFile file, String folder) throws IOException {
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.'));
        }
        String name = UUID.randomUUID() + ext;
        Path targetDir = Path.of(rootDir, folder).toAbsolutePath().normalize();
        Files.createDirectories(targetDir);
        Path targetFile = targetDir.resolve(name);
        try (var in = file.getInputStream()) {
            Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);
        }
        String relative = folder + "/" + name; // e.g. videos/uuid.mp4
        log.info("[LocalStorage] Stored file path={} relative={}", targetFile, relative);
        return relative; // callers will transform to /uploads/{relative}
    }
}
