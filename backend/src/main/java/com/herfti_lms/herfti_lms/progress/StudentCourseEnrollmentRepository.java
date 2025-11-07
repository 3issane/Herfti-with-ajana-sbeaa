package com.herfti_lms.herfti_lms.progress;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentCourseEnrollmentRepository extends JpaRepository<StudentCourseEnrollment, Long> {
    Optional<StudentCourseEnrollment> findByStudentIdAndCourseCourseId(Long studentId, Long courseId);
}
