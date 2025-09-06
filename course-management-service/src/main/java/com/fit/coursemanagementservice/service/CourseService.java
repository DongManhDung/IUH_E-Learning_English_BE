package com.fit.coursemanagementservice.service;

import com.fit.coursemanagementservice.dto.request.LessonRequest;
import com.fit.coursemanagementservice.dto.response.LessonResponse;
import com.fit.coursemanagementservice.entity.CourseLesson;
import com.fit.coursemanagementservice.feign.*;
import com.fit.coursemanagementservice.repository.CourseLessonRepository;
import com.fit.coursemanagementservice.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final CourseLessonRepository courseLessonRepository;
    private final SpeakingServiceClient speakingClient;
    private final ListeningServiceClient listeningClient;
    private final ReadingServiceClient readingClient;
    private final WritingServiceClient writingClient;
    private final PraticingServiceClient praticingClient;

    public CourseLesson pushLesson(Long courseLessonId){
        CourseLesson lesson = courseLessonRepository.findById(courseLessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        LessonRequest req = new LessonRequest();
        req.setOriginCourseId(lesson.getCourseId());
        req.setPayload(lesson.getPlaceholderPayload());

        LessonResponse resp = switch(lesson.getServiceType()){
            case SPEAKING -> speakingClient.createLesson(req);
            case LISTENING -> listeningClient.createLesson(req);
            case READING -> readingClient.createLesson(req);
            case WRITING -> writingClient.createLesson(req);
            case PRATICING -> praticingClient.createLesson(req);
        };

        lesson.setLessonId(resp.getLessonId());
        lesson.setUpdatedAt(LocalDateTime.now());
        return courseLessonRepository.save(lesson);
    }
}
