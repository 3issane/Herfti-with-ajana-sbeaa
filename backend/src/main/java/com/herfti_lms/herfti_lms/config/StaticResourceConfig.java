package com.herfti_lms.herfti_lms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/**
 * Serve locally stored uploads from /uploads/** URLs. Stored file references in the DB are
 * now relative paths (e.g. "videos/uuid.mp4") and clients should prepend "/uploads/" when
 * constructing the actual URL ("/uploads/videos/uuid.mp4").
 */
@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {
    @Value("${storage.local.root:uploads}")
    private String rootDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
    Path uploadDir = Path.of(rootDir).toAbsolutePath().normalize();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadDir.toUri().toString())
                .setCachePeriod(3600);
    }
}
