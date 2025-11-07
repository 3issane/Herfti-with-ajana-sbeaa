package com.herfti_lms.herfti_lms.progress.dto;

public record CourseProgressResponse(
        Long courseId,
        Integer completedVideos,
        Integer totalVideos,
        Double progressPercent,
        boolean enrolled
) {}
