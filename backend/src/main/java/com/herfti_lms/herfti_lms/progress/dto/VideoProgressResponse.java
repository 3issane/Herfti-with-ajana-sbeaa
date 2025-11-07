package com.herfti_lms.herfti_lms.progress.dto;

import com.herfti_lms.herfti_lms.progress.ProgressStatus;

public record VideoProgressResponse(
        Long videoId,
        Integer lastPositionSec,
        Double watchedPercent,
        ProgressStatus status
) {}
