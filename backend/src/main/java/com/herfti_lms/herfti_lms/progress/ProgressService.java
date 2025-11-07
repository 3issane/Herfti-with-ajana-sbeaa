package com.herfti_lms.herfti_lms.progress;

import com.herfti_lms.herfti_lms.course.CourseVideo;
import com.herfti_lms.herfti_lms.course.CourseVideoRepository;
import com.herfti_lms.herfti_lms.progress.dto.CourseProgressResponse;
import com.herfti_lms.herfti_lms.progress.dto.UpdateVideoProgressRequest;
import com.herfti_lms.herfti_lms.progress.dto.VideoProgressResponse;
import com.herfti_lms.herfti_lms.student.Student;
import com.herfti_lms.herfti_lms.student.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ProgressService {
    private final StudentRepository studentRepository;
    private final CourseVideoRepository courseVideoRepository;
    private final StudentVideoProgressRepository videoProgressRepository;
    private final StudentCourseEnrollmentRepository enrollmentRepository;

    public ProgressService(StudentRepository studentRepository,
                           CourseVideoRepository courseVideoRepository,
                           StudentVideoProgressRepository videoProgressRepository,
                           StudentCourseEnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.courseVideoRepository = courseVideoRepository;
        this.videoProgressRepository = videoProgressRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    private Student getStudentOrThrow(String email) {
        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Student not found for email: " + email));
    }

    @Transactional
    public VideoProgressResponse upsertVideoProgress(String email, Long videoId, UpdateVideoProgressRequest req) {
        Student student = getStudentOrThrow(email);
        CourseVideo video = courseVideoRepository.findById(videoId)
                .orElseThrow(() -> new EntityNotFoundException("Video not found: " + videoId));

        var vp = videoProgressRepository.findByStudentIdAndVideoId(student.getId(), videoId)
                .orElseGet(() -> new StudentVideoProgress(student, video));

        Integer duration = (req.durationSec() != null && req.durationSec() > 0) ? req.durationSec() : video.getDurationSeconds();
        if (duration == null || duration <= 0) {
            // if duration unknown, still update lastPosition and mark in-progress, percent unknown (keep previous)
            duration = null;
        }

        // Update last position if provided
        if (req.lastPositionSec() != null && req.lastPositionSec() >= 0) {
            vp.setLastPositionSec(req.lastPositionSec());
        }

        // Update watchedSeconds aggregately if client provides deltas
        if (req.watchedDeltaSec() != null && req.watchedDeltaSec() > 0) {
            int current = vp.getWatchedSeconds() != null ? vp.getWatchedSeconds() : 0;
            int next = current + req.watchedDeltaSec();
            if (duration != null) next = Math.min(next, duration);
            vp.setWatchedSeconds(next);
            if (duration != null && duration > 0) {
                vp.setWatchedPercent(Math.min(100.0, (next * 100.0) / duration));
            }
        } else if (duration != null && vp.getLastPositionSec() != null) {
            // Best-effort: derive watched from last position if deltas not sent
            int derived = Math.max(vp.getWatchedSeconds() != null ? vp.getWatchedSeconds() : 0, vp.getLastPositionSec());
            derived = Math.min(derived, duration);
            vp.setWatchedSeconds(derived);
            vp.setWatchedPercent(Math.min(100.0, (derived * 100.0) / duration));
        }

        // Status transitions
        Instant now = Instant.now();
        if (vp.getFirstStartedAt() == null) vp.setFirstStartedAt(now);

        ProgressStatus newStatus = ProgressStatus.IN_PROGRESS;
        if (duration != null && vp.getWatchedPercent() != null && vp.getWatchedPercent() >= 90.0) {
            newStatus = ProgressStatus.COMPLETED;
            if (vp.getCompletedAt() == null) vp.setCompletedAt(now);
        }
        vp.setStatus(newStatus);

        vp = videoProgressRepository.save(vp);

        // Upsert enrollment and update aggregates
        Long courseId = video.getCourse().getCourseId();
        var enrollment = enrollmentRepository.findByStudentIdAndCourseCourseId(student.getId(), courseId)
                .orElseGet(() -> {
                    var e = new StudentCourseEnrollment(student, video.getCourse());
                    e.setStartedAt(now);
                    e.setTotalVideos((int) courseVideoRepository.countByCourseCourseId(courseId));
                    return e;
                });
        // Recompute completed count and percent for robustness
        int total = enrollment.getTotalVideos() != null ? enrollment.getTotalVideos() : (int) courseVideoRepository.countByCourseCourseId(courseId);
        int completed = (int) videoProgressRepository.countByStudentIdAndVideoCourseCourseIdAndStatus(student.getId(), courseId, ProgressStatus.COMPLETED);
        double percent = total > 0 ? (completed * 100.0) / total : 0.0;
        enrollment.setTotalVideos(total);
        enrollment.setCompletedVideos(completed);
        enrollment.setProgressPercent(percent);
        enrollment.setLastActivityAt(now);
        enrollmentRepository.save(enrollment);

        return new VideoProgressResponse(videoId, vp.getLastPositionSec(), vp.getWatchedPercent(), vp.getStatus());
    }

    @Transactional(readOnly = true)
    public VideoProgressResponse getVideoProgress(String email, Long videoId) {
        Student student = getStudentOrThrow(email);
        var vp = videoProgressRepository.findByStudentIdAndVideoId(student.getId(), videoId)
                .orElse(null);
        if (vp == null) {
            return new VideoProgressResponse(videoId, 0, 0.0, ProgressStatus.NOT_STARTED);
        }
        return new VideoProgressResponse(videoId, vp.getLastPositionSec(), vp.getWatchedPercent(), vp.getStatus());
    }

    @Transactional(readOnly = true)
    public CourseProgressResponse getCourseProgress(String email, Long courseId) {
        Student student = getStudentOrThrow(email);
        var enrollment = enrollmentRepository.findByStudentIdAndCourseCourseId(student.getId(), courseId)
                .orElse(null);
        if (enrollment == null) {
            int total = (int) courseVideoRepository.countByCourseCourseId(courseId);
            return new CourseProgressResponse(courseId, 0, total, 0.0, false);
        }
        return new CourseProgressResponse(courseId,
                enrollment.getCompletedVideos(),
                enrollment.getTotalVideos(),
                enrollment.getProgressPercent(),
                true);
    }
}
