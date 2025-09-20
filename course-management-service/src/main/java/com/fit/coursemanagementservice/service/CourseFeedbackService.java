package com.fit.coursemanagementservice.service;

import com.fit.coursemanagementservice.dto.request.FeedbackRequest;
import com.fit.coursemanagementservice.entity.CourseFeedback;
import com.fit.coursemanagementservice.repository.CourseFeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseFeedbackService {
    private final CourseFeedbackRepository courseFeedbackRepository;

    // Dành cho học viên - chức năng gửi feedback sau khi trải nghiệm khóa học
    public CourseFeedback submitFeedback(UUID courseId, UUID userId, FeedbackRequest request) {
        if(request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        CourseFeedback feedback = CourseFeedback.builder()
                .courseId(courseId)
                .userId(userId)
                .feedbackText(request.getFeedbackText())
                .rating(request.getRating())
                .tags(request.getTags())
                .createdAt(LocalDateTime.now())
                .build();

        return courseFeedbackRepository.save(feedback);
    }

    // Lấy tất cả feedback của một khóa học
    public List<CourseFeedback> getFeedbacksByCourse(UUID courseId) {
        List<CourseFeedback> feedbacks = courseFeedbackRepository.findByCourseIdOrderByCreatedAtDesc(courseId);

        // Sinh anonymousName từ userId
        feedbacks.forEach(f -> f.setAnonymousName(generateAnonymousName(f.getUserId()).toString()));

        return feedbacks;
    }

    // Lấy tất cả feedback của một học viên
    public List<CourseFeedback> getFeedbacksByUser(UUID userId) {
        return courseFeedbackRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // Sinh tên động vật ẩn danh từ userId
    public Map<String, String> generateAnonymousName(UUID userId) {
        int hash = Math.abs(userId.hashCode());

        String[] animals = {"Mèo","Chó","Vịt","Gà","Thỏ","Cá","Hổ","Sư tử","Khỉ","Voi","Cừu","Ngựa","Rùa"};
        String[] adjectives = {"Ngộ nghĩnh","Dễ thương","Xinh xắn","Tinh nghịch","Vui vẻ","Tinh tế","Hóm hỉnh","Nhí nhảnh"};



        Map<String, String> animalImages = new HashMap<>();
        animalImages.put("Mèo", "https://i.postimg.cc/XXMtzDzJ/Cat.jpg");
        animalImages.put("Chó", "https://i.postimg.cc/s2wdgmv6/Dog.jpg");
        animalImages.put("Vịt", "https://i.postimg.cc/L8S8qy82/Duck.jpg");
        animalImages.put("Gà", "https://i.postimg.cc/ZRdGxSwg/Chicken.jpg");
        animalImages.put("Thỏ", "https://i.postimg.cc/8CrKqbLf/Rabbit.jpg");
        animalImages.put("Cá", "https://i.postimg.cc/7YYBx4gk/Fish.jpg");
        animalImages.put("Hổ", "https://i.postimg.cc/d0d6WVK8/Tiger.jpg");
        animalImages.put("Sư tử", "https://i.postimg.cc/85f7d7QS/Lion.jpg");
        animalImages.put("Khỉ", "https://i.postimg.cc/Cx0bFsyf/Monkey.jpg");
        animalImages.put("Voi", "https://i.postimg.cc/fL7NhsYd/Elephant.jpg");
        animalImages.put("Cừu", "https://i.postimg.cc/2yjPRZkp/Sheep.jpg");
        animalImages.put("Ngựa", "https://i.postimg.cc/Jz9VD0qJ/Horse.jpg");
        animalImages.put("Rùa", "https://i.postimg.cc/V6mhnCbS/Turtle.jpg");

        String animal = animals[hash % animals.length];
        String adjective = adjectives[hash % adjectives.length];
        String nickname = animal + " " + adjective + " ẩn danh";

        String imageUrl = animalImages.getOrDefault(animal,
                "https://images.pexels.com/photos/1459390/pexels-photo-1459390.jpeg");

        Map<String, String> result = new HashMap<>();
        result.put("nickname", nickname);
        result.put("imageUrl", imageUrl);

        return result;
    }
}
