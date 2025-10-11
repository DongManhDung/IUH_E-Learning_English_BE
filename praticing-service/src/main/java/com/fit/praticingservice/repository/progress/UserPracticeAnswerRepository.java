package com.fit.praticingservice.repository.progress;

import com.fit.praticingservice.entity.progress.UserPracticeAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserPracticeAnswerRepository extends JpaRepository<UserPracticeAnswer, Long> {
    List<UserPracticeAnswer> findByUserIdAndActivityTypeAndActivityIdAndExerciseTypeOrderByQuestionNumber(
            String userId, String activityType, Long activityId, String exerciseType);
    
    List<UserPracticeAnswer> findByUserIdAndActivityTypeOrderByAnsweredAtDesc(String userId, String activityType);
    
    List<UserPracticeAnswer> findByUserIdOrderByAnsweredAtDesc(String userId);
    
    void deleteByUserIdAndActivityTypeAndActivityIdAndExerciseType(
            String userId, String activityType, Long activityId, String exerciseType);
}