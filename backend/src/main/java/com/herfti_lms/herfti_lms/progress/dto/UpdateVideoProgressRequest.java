package com.herfti_lms.herfti_lms.progress.dto;

public record UpdateVideoProgressRequest(
        Integer lastPositionSec,
        Integer durationSec,
        Integer watchedDeltaSec
) {}
