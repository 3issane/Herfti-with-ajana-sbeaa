package com.herfti_lms.herfti_lms.course;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CourseVideoService {
    private final CourseRepository courseRepository;
    private final CourseSectionRepository sectionRepository;
    private final CourseVideoRepository videoRepository;

    public CourseVideoService(CourseRepository courseRepository, CourseSectionRepository sectionRepository, CourseVideoRepository videoRepository) {
        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
        this.videoRepository = videoRepository;
    }

    @Transactional
    public CourseVideo addVideo(Long sectionId, String title, String description, String videoPath) {
        CourseSection section = sectionRepository.findById(sectionId).orElseThrow(() -> new NoSuchElementException("Section not found"));
        Course course = section.getCourse();
        int order = videoRepository.findBySectionOrderByOrderIndexAsc(section).size();
        CourseVideo video = new CourseVideo(course, section, title, description, order, videoPath);
        return videoRepository.save(video);
    }

    @Transactional
    public void reorderVideos(Long sectionId, List<Long> orderedIds) {
        CourseSection section = sectionRepository.findById(sectionId).orElseThrow(() -> new NoSuchElementException("Section not found"));
        List<CourseVideo> videos = videoRepository.findBySectionOrderByOrderIndexAsc(section);
        Map<Long, CourseVideo> map = new HashMap<>();
        for (CourseVideo v : videos) map.put(v.getId(), v);
        for (int i = 0; i < orderedIds.size(); i++) {
            CourseVideo v = map.get(orderedIds.get(i));
            if (v != null) v.setOrderIndex(i);
        }
        videoRepository.saveAll(videos);
    }

    @Transactional
    public CourseVideo moveVideo(Long videoId, Long targetSectionId, Integer targetPosition) {
        CourseVideo video = videoRepository.findById(videoId).orElseThrow(() -> new NoSuchElementException("Video not found"));
        CourseSection fromSection = video.getSection();
        CourseSection toSection = sectionRepository.findById(targetSectionId).orElseThrow(() -> new NoSuchElementException("Target section not found"));

        if (fromSection.getId().equals(toSection.getId())) {
            // same section reorder
            List<CourseVideo> vids = videoRepository.findBySectionOrderByOrderIndexAsc(fromSection);
            vids.removeIf(v -> v.getId().equals(videoId));
            if (targetPosition == null || targetPosition < 0 || targetPosition > vids.size()) targetPosition = vids.size();
            vids.add(targetPosition, video);
            for (int i = 0; i < vids.size(); i++) vids.get(i).setOrderIndex(i);
            return videoRepository.saveAll(vids).stream().filter(v -> v.getId().equals(videoId)).findFirst().orElse(video);
        }

        // Remove from old section
        List<CourseVideo> fromVideos = videoRepository.findBySectionOrderByOrderIndexAsc(fromSection);
        fromVideos.removeIf(v -> v.getId().equals(videoId));
        for (int i = 0; i < fromVideos.size(); i++) fromVideos.get(i).setOrderIndex(i);
        videoRepository.saveAll(fromVideos);

        // Add to new section list
        List<CourseVideo> toVideos = videoRepository.findBySectionOrderByOrderIndexAsc(toSection);
        if (targetPosition == null || targetPosition < 0 || targetPosition > toVideos.size()) targetPosition = toVideos.size();
        video.setSection(toSection);
        video.setCourse(toSection.getCourse());
        toVideos.add(targetPosition, video);
        for (int i = 0; i < toVideos.size(); i++) toVideos.get(i).setOrderIndex(i);
        videoRepository.saveAll(toVideos);
        return video;
    }

    @Transactional
    public void deleteVideo(Long videoId) {
        CourseVideo video = videoRepository.findById(videoId).orElseThrow(() -> new NoSuchElementException("Video not found"));
        CourseSection section = video.getSection();
        videoRepository.delete(video);
        List<CourseVideo> remaining = videoRepository.findBySectionOrderByOrderIndexAsc(section);
        for (int i = 0; i < remaining.size(); i++) remaining.get(i).setOrderIndex(i);
        videoRepository.saveAll(remaining);
    }

    @Transactional
    public CourseVideo updateVideo(Long videoId, String title, String description) {
        CourseVideo video = videoRepository.findById(videoId).orElseThrow(() -> new NoSuchElementException("Video not found"));
        if (title != null && !title.isBlank()) {
            video.setTitle(title);
        }
        if (description != null) {
            // allow clearing description by sending empty string
            video.setDescription(description.isBlank() ? null : description);
        }
        // ensure updatedAt refresh even if only description changed (hibernate @PreUpdate may suffice, but we force it)
        video.setUpdatedAt(java.time.Instant.now());
        return videoRepository.save(video);
    }
}