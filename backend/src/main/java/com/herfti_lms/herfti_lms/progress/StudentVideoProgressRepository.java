package com.herfti_lms.herfti_lms.progress;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentVideoProgressRepository extends JpaRepository<StudentVideoProgress, Long> {
    Optional<StudentVideoProgress> findByStudentIdAndVideoId(Long studentId, Long videoId);
    long countByStudentIdAndVideoCourseCourseIdAndStatus(Long studentId, Long courseId, ProgressStatus status);
}
