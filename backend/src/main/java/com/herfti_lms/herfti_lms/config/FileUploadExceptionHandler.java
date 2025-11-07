package com.herfti_lms.herfti_lms.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;

@ControllerAdvice
public class FileUploadExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(FileUploadExceptionHandler.class);

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> handleMaxUpload(MaxUploadSizeExceededException ex) {
        log.warn("[Upload] Rejected file over configured size limit: {}", ex.getMessage());
        return ResponseEntity.status(413).body(Map.of("error", "File too large"));
    }
}
