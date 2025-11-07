package com.herfti_lms.herfti_lms.course;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseVideoRepository extends JpaRepository<CourseVideo, Long> {
    long countByCourseCourseId(Long courseId);
    List<CourseVideo> findAllByCourseCourseId(Long courseId);
    List<CourseVideo> findBySectionOrderByOrderIndexAsc(CourseSection section);
    // Additional course-wide ordering queries can be added later if required.
}