package com.herfti_lms.herfti_lms.course;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseSectionRepository extends JpaRepository<CourseSection, Long> {
    List<CourseSection> findByCourseOrderByOrderIndexAsc(Course course);
    List<CourseSection> findByCourse_CourseIdOrderByOrderIndexAsc(Long courseId);
}