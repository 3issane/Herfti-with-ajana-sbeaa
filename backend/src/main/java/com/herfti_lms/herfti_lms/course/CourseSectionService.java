package com.herfti_lms.herfti_lms.course;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CourseSectionService {
    private final CourseRepository courseRepository;
    private final CourseSectionRepository sectionRepository;

    public CourseSectionService(CourseRepository courseRepository, CourseSectionRepository sectionRepository) {
        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseSection> listSections(Long courseId) {
        List<CourseSection> sections = sectionRepository.findByCourse_CourseIdOrderByOrderIndexAsc(courseId);
        // force initialize videos list size to avoid lazy issues during custom mapping
        for (CourseSection s : sections) {
            s.getVideos().size();
        }
        return sections;
    }

    @Transactional
    public CourseSection createSection(Long courseId, String title) {
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new NoSuchElementException("Course not found"));
        int order = sectionRepository.findByCourseOrderByOrderIndexAsc(course).size();
        CourseSection section = new CourseSection(course, title, order);
        return sectionRepository.save(section);
    }

    @Transactional
    public void reorderSections(Long courseId, List<Long> orderedIds) {
        List<CourseSection> sections = sectionRepository.findByCourse_CourseIdOrderByOrderIndexAsc(courseId);
        Map<Long, CourseSection> map = new HashMap<>();
        for (CourseSection s : sections) map.put(s.getId(), s);
        for (int i = 0; i < orderedIds.size(); i++) {
            CourseSection s = map.get(orderedIds.get(i));
            if (s != null) s.setOrderIndex(i);
        }
        sectionRepository.saveAll(sections);
    }

    @Transactional
    public CourseSection renameSection(Long sectionId, String newTitle) {
        CourseSection s = sectionRepository.findById(sectionId).orElseThrow(() -> new NoSuchElementException("Section not found"));
        s.setTitle(newTitle);
        return sectionRepository.save(s);
    }

    @Transactional
    public void deleteSection(Long sectionId) {
        CourseSection s = sectionRepository.findById(sectionId).orElseThrow(() -> new NoSuchElementException("Section not found"));
        Course course = s.getCourse();
        sectionRepository.delete(s);
        // reindex remaining
        List<CourseSection> remaining = sectionRepository.findByCourseOrderByOrderIndexAsc(course);
        for (int i = 0; i < remaining.size(); i++) remaining.get(i).setOrderIndex(i);
        sectionRepository.saveAll(remaining);
    }
}