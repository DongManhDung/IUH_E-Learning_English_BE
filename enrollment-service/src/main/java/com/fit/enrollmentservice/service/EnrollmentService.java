package com.fit.enrollmentservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.enrollmentservice.constant.EnrollmentStatus;
import com.fit.enrollmentservice.constant.ExerciseType;
import com.fit.enrollmentservice.constant.PaymentMethod;
import com.fit.enrollmentservice.dto.courseManagement.CourseContentDTO;
import com.fit.enrollmentservice.dto.courseManagement.CourseDTO;
import com.fit.enrollmentservice.dto.exercise.*;
import com.fit.enrollmentservice.dto.request.EnrollRequest;
import com.fit.enrollmentservice.dto.response.AiScoreResult;
import com.fit.enrollmentservice.dto.response.EnrollResponse;
import com.fit.enrollmentservice.dto.response.EnrollmentWithCourseResponse;
import com.fit.enrollmentservice.entity.Enrollment;
import com.fit.enrollmentservice.feign.CourseManagementClient;
import com.fit.enrollmentservice.repository.EnrollmentRepository;
import com.fit.enrollmentservice.service.exercises.AssemblyAIClient;
import com.fit.enrollmentservice.service.exercises.OpenAIClient;
import com.ibm.icu.text.RuleBasedNumberFormat;
import lombok.RequiredArgsConstructor;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseManagementClient courseManagementClient;
    private final AssemblyAIClient assemblyAIClient;
    private final OpenAIClient openAiClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Tạo mới một enrollment cho user và course
    public Enrollment createEnrollment(UUID userId, UUID courseId, String courseName, String description, String courseThumbnail,
                                       BigDecimal coursePrice, UUID paymentId, BigDecimal amountPaid, String currency, PaymentMethod paymentMethod) {
        Enrollment enrollment = Enrollment.builder()
                .userId(userId)
                .courseId(courseId)
                .courseName(courseName)
                .description(description)
                .courseThumbnail(courseThumbnail)
                .coursePrice(coursePrice)
                .paymentId(paymentId)
                .amountPaid(amountPaid)
                .currency(currency)
                .paymentMethod(paymentMethod)
                .status(EnrollmentStatus.ACTIVE)
                .enrolledAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .progressPercentage(0)
                .build();

        return enrollmentRepository.save(enrollment);
    }

    // Lấy danh sách enrollment theo user
    public List<EnrollResponse> getEnrollmentsByUser(UUID userId) {
        List<Enrollment> enrollments = enrollmentRepository.findByUserId(userId);
        return enrollments.stream().map(e -> EnrollResponse.builder()
                .enrollmentId(e.getId())
                .userId(e.getUserId())
                .courseId(e.getCourseId())
                .courseName(e.getCourseName())
                .courseThumbnail(e.getCourseThumbnail())
                .coursePrice(e.getCoursePrice())
                .paymentId(e.getPaymentId())
                .amountPaid(e.getAmountPaid())
                .currency(e.getCurrency())
                .status(e.getStatus())
                .enrolledAt(e.getEnrolledAt())
                .updatedAt(e.getUpdatedAt())
                .completedAt(e.getCompletedAt())
                .cancelledAt(e.getCancelledAt())
                .progressPercentage(e.getProgressPercentage())
                .rating(e.getRating())
                .feedback(e.getFeedback())
                .build()
        ).toList();
    }

    // Lấy danh sách enrollment theo course
    public List<Enrollment> getEnrollmentsByCourse(UUID courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }

    // Hủy một enrollment
    public Enrollment cancelEnrollment(UUID enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        enrollment.setUpdatedAt(LocalDateTime.now());

        return enrollmentRepository.save(enrollment);
    }

    // Lấy tất cả enrollment
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    // Lấy nội dung của khóa học mà người dùng đã mua
    public EnrollmentWithCourseResponse getMyCourses(UUID userId, UUID courseId) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        CourseDTO course = courseManagementClient.getCourseById(courseId);
        List<CourseContentDTO> contents = courseManagementClient.getAllContents(courseId);

        List<CourseContentDTO> mappedContents = contents.stream()
                .map(c -> new CourseContentDTO(
                        c.getId(),
                        c.getContentType(),
                        c.getContentDataJson(),
                        c.isPreview(),
                        c.getOrderIndex(),
                        ExerciseType.fromContentType(c.getContentType().name())
                ))
                .toList();

        return EnrollmentWithCourseResponse.builder()
                .enrollmentId(enrollment.getId())
                .courseId(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .thumbnailUrl(course.getThumbnailUrl())
                .duration(course.getDuration())
                .level(course.getLevel().name())
                .currency(course.getCurrency())
                .enrolledAt(enrollment.getEnrolledAt())
                .contents(mappedContents)
                .build();
    }


    // Phần bài tập tương ứng
    // Bài tập Speaking nếu ExerciseType = RECORD_AND_COMPARE
    public SpeakingExerciseResultDTO checkSpeakingExercise(UUID userId, UUID enrollmentId, Long contentId, MultipartFile audioFile) {
        // Lấy enrollment
        Enrollment enrollment = enrollmentRepository.findByIdAndUserId(enrollmentId, userId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found for user"));

        // Lấy tất cả nội dung khóa học
        List<CourseContentDTO> contents = courseManagementClient.getAllContents(enrollment.getCourseId());

        // Tìm bài học tương ứng
        CourseContentDTO content = contents.stream()
                .filter(c -> c.getId().equals(contentId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Course content not found"));

        try {
            // Transcribe audio
            String transcript = assemblyAIClient.transcribe(audioFile);

            // Lấy đáp án từ contentDataJson
            JsonNode root = objectMapper.readTree(content.getContentDataJson());
            JsonNode answerNode = root.get("answer");
            if (answerNode == null || answerNode.asText().isEmpty()) {
                throw new RuntimeException("No answer found in contentDataJson");
            }
            String expectedAnswer = answerNode.asText();

            // So sánh transcript với đáp án
            LevenshteinDistance levenshtein = new LevenshteinDistance();
            String normalizedTranscript = normalizeText(transcript);
            String normalizedExpected = normalizeText(expectedAnswer);

            int distance = levenshtein.apply(normalizedTranscript, normalizedExpected);
            int maxLen = Math.max(normalizedTranscript.length(), normalizedExpected.length());
            double score = (1.0 - ((double) distance / maxLen)) * 100;
            score = Math.max(0, Math.min(100, score));

            // Quản lý content đã hoàn thành chỉ khi score >= 70
            if (score >= 70.0) {
                Set<Long> completedContentIds = new HashSet<>();
                if (enrollment.getCompletedContentIdsJson() != null && !enrollment.getCompletedContentIdsJson().isEmpty()) {
                    completedContentIds = new ObjectMapper()
                            .readValue(enrollment.getCompletedContentIdsJson(), new TypeReference<Set<Long>>() {});
                }

                boolean firstTimeCompleting = completedContentIds.add(contentId);

                // Cập nhật progressPercentage nếu là lần đầu làm content này
                if (firstTimeCompleting) {
                    int totalContents = contents.size();
                    int completedCount = completedContentIds.size();
                    int progressPercentage = (int) Math.round((completedCount * 100.0) / totalContents);
                    enrollment.setProgressPercentage(progressPercentage);

                    // Lưu lại content đã hoàn thành
                    enrollment.setCompletedContentIdsJson(new ObjectMapper().writeValueAsString(completedContentIds));
                    enrollmentRepository.save(enrollment);
                }
            }


            // Trả về DTO
            return SpeakingExerciseResultDTO.builder()
                    .transcript(transcript)
                    .score(score)
                    .contentId(contentId)
                    .expectedAnswer(expectedAnswer)
                    .progressPercentage(enrollment.getProgressPercentage())
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Error checking speaking exercise", e);
        }
    }

    // Hàm chuẩn hóa text để so sánh (loại bỏ dấu câu, chuẩn hóa khoảng trắng, chữ thường, chuyển số thành chữ)
    private String normalizeText(String text) {
        RuleBasedNumberFormat formatter = new RuleBasedNumberFormat(Locale.ENGLISH, RuleBasedNumberFormat.SPELLOUT);

        // regex tìm tất cả số trong text
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            long number = Long.parseLong(matcher.group());
            String word = formatter.format(number);
            matcher.appendReplacement(sb, word);
        }
        matcher.appendTail(sb);

        // chuẩn hóa chữ thường, bỏ dấu câu, khoảng trắng
        return sb.toString().toLowerCase()
                .replaceAll("[^a-z\\s]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    // Bài tập Listening nếu ExerciseType = FILL_IN_BLANK_AUDIO
    public ListeningExerciseResultDTO checkListeningExercise(UUID userId, UUID enrollmentId, Long contentId, String userAnswer) {
        // Lấy enrollment
        Enrollment enrollment = enrollmentRepository.findByIdAndUserId(enrollmentId, userId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found for user"));

        // Lấy tất cả nội dung khóa học
        List<CourseContentDTO> contents = courseManagementClient.getAllContents(enrollment.getCourseId());

        // Tìm content tương ứng
        CourseContentDTO content = contents.stream()
                .filter(c -> c.getId().equals(contentId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Course content not found"));
        System.out.println(content);

        try {
            // Lấy đáp án đúng từ contentDataJson
            JsonNode root = objectMapper.readTree(content.getContentDataJson());
            String expectedAnswer = root.get("answer").asText().trim().toUpperCase();
            String userAns = userAnswer.trim().toUpperCase();

            // So sánh
            double score = expectedAnswer.equals(userAns) ? 100.0 : 0.0;

            // Cập nhật completedContentIdsJson
            Set<Long> completedContentIds;
            if (enrollment.getCompletedContentIdsJson() == null || enrollment.getCompletedContentIdsJson().isEmpty()) {
                completedContentIds = new HashSet<>();
            } else {
                completedContentIds = objectMapper.readValue(enrollment.getCompletedContentIdsJson(), new TypeReference<Set<Long>>() {});
            }

            if (score == 100.0 && !completedContentIds.contains(contentId)) {
                completedContentIds.add(contentId);

                // Cập nhật progressPercentage
                int totalContents = contents.size();
                int newProgress = (int) Math.round((completedContentIds.size() * 100.0) / totalContents);
                enrollment.setProgressPercentage(newProgress);

                // Lưu completedContentIdsJson
                enrollment.setCompletedContentIdsJson(objectMapper.writeValueAsString(completedContentIds));
                enrollmentRepository.save(enrollment);
            }

            // Trả về DTO
            return ListeningExerciseResultDTO.builder()
                    .contentId(contentId)
                    .score(score)
                    .progressPercentage(enrollment.getProgressPercentage())
                    .audioUrl(root.get("audioUrl").asText())
                    .userAnswer(userAns)
                    .expectedAnswer(expectedAnswer)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Error checking listening exercise", e);
        }
    }

    // Bài tập Reading nếu ExerciseType = READING_COMPREHENSION
    public ReadingExerciseResultDTO checkReadingExercise(UUID userId ,UUID enrollmentId, Long contentId, String userAnswer) {
        // Lấy enrollment
        Enrollment enrollment = enrollmentRepository.findByIdAndUserId(enrollmentId, userId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found for user"));

        // Lấy tất cả nội dung khóa học
        List<CourseContentDTO> contents = courseManagementClient.getAllContents(enrollment.getCourseId());

        // Tìm content tương ứng
        CourseContentDTO content = contents.stream()
                .filter(c -> c.getId().equals(contentId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Course content not found"));

        try {
            // Lấy đáp án đúng từ contentDataJson
            JsonNode root = objectMapper.readTree(content.getContentDataJson());
            String expectedAnswer = root.get("answer").asText().trim().toUpperCase();
            String userAns = userAnswer.trim().toUpperCase();

            // So sánh đúng/sai
            double score = expectedAnswer.equalsIgnoreCase(userAns) ? 100.0 : 0.0;

            // Cập nhật completedContentIdsJson
            Set<Long> completedContentIds;
            if (enrollment.getCompletedContentIdsJson() == null || enrollment.getCompletedContentIdsJson().isEmpty()) {
                completedContentIds = new HashSet<>();
            } else {
                completedContentIds = objectMapper.readValue(
                        enrollment.getCompletedContentIdsJson(),
                        new TypeReference<Set<Long>>() {}
                );
            }

            if (score == 100.0 && !completedContentIds.contains(contentId)) {
                completedContentIds.add(contentId);

                // Cập nhật progressPercentage
                int totalContents = contents.size();
                int newProgress = (int) Math.round((completedContentIds.size() * 100.0) / totalContents);
                enrollment.setProgressPercentage(newProgress);

                // Lưu completedContentIdsJson
                enrollment.setCompletedContentIdsJson(objectMapper.writeValueAsString(completedContentIds));
                enrollmentRepository.save(enrollment);
            }

            // Trả về DTO
            return ReadingExerciseResultDTO.builder()
                    .contentId(contentId)
                    .score(score)
                    .progressPercentage(enrollment.getProgressPercentage())
                    .question(root.has("question") ? root.get("question").asText() : "")
                    .options(root.has("options") ? root.get("options").asText() : "")
                    .expectedAnswer(expectedAnswer)
                    .userAnswer(userAns)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Error checking reading exercise", e);
        }
    }

    // Bài tập Writing nếu ExerciseType = SHORT_ESSAY
    public WritingExerciseResultDTO checkWritingExercise(UUID userId, UUID enrollmentId, Long contentId, String userEssay) {
        Enrollment enrollment = enrollmentRepository.findByIdAndUserId(enrollmentId, userId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found for user"));

        List<CourseContentDTO> contents = courseManagementClient.getAllContents(enrollment.getCourseId());

        CourseContentDTO content = contents.stream()
                .filter(c -> c.getId().equals(contentId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Course content not found"));

        try {
            JsonNode root = objectMapper.readTree(content.getContentDataJson());
            String question = root.has("question") ? root.get("question").asText() : "";
            String imageUrl = root.has("imageUrl") ? root.get("imageUrl").asText() : null;

            // gọi OpenAI để chấm
            AiScoreResult aiResult = openAiClient.scoreEssay(userEssay, question, imageUrl, 100.0);
            double score = aiResult.getScore();
            String feedback = aiResult.getFeedback();

            // Tạo ngưỡng để pass
            double threshold = 70.0;

            Set<Long> completedContentIds;
            if (enrollment.getCompletedContentIdsJson() == null || enrollment.getCompletedContentIdsJson().isEmpty()) {
                completedContentIds = new HashSet<>();
            } else {
                completedContentIds = objectMapper.readValue(
                        enrollment.getCompletedContentIdsJson(),
                        new TypeReference<Set<Long>>() {}
                );
            }

            if (score >= threshold && !completedContentIds.contains(contentId)) {
                completedContentIds.add(contentId);
                int totalContents = contents.size();
                int newProgress = (int) Math.round((completedContentIds.size() * 100.0) / totalContents);
                enrollment.setProgressPercentage(newProgress);
                enrollment.setCompletedContentIdsJson(objectMapper.writeValueAsString(completedContentIds));
                enrollmentRepository.save(enrollment);
            }

            return WritingExerciseResultDTO.builder()
                    .contentId(contentId)
                    .question(root.has("question") ? root.get("question").asText() : "")
                    .score(score)
                    .progressPercentage(enrollment.getProgressPercentage())
                    .userContent(userEssay)
                    .imageUrl(root.has("imageUrl") ? root.get("imageUrl").asText() : "")
                    .feedback(feedback)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Error checking writing exercise", e);
        }
    }

    // Bài tập PRATICING nếu ExerciseType = QUIZ_MIXED
    public PracticingExerciseResultDTO completePracticingExercise(UUID userId,UUID enrollmentId, Long contentId) {
        Enrollment enrollment = enrollmentRepository.findByIdAndUserId(enrollmentId, userId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found for user"));

        // Lấy tất cả nội dung khóa học
        List<CourseContentDTO> contents = courseManagementClient.getAllContents(enrollment.getCourseId());

        // Tìm content tương ứng
        CourseContentDTO content = contents.stream()
                .filter(c -> c.getId().equals(contentId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Course content not found"));

        try {
            // Lấy danh sách completedContentIdsJson
            Set<Long> completedContentIds;
            if (enrollment.getCompletedContentIdsJson() == null || enrollment.getCompletedContentIdsJson().isEmpty()) {
                completedContentIds = new HashSet<>();
            } else {
                completedContentIds = objectMapper.readValue(
                        enrollment.getCompletedContentIdsJson(),
                        new TypeReference<Set<Long>>() {}
                );
            }

            // Nếu chưa hoàn thành thì thêm vào
            if (!completedContentIds.contains(contentId)) {
                completedContentIds.add(contentId);

                // Tính lại progress
                int totalContents = contents.size();
                int newProgress = (int) Math.round((completedContentIds.size() * 100.0) / totalContents);
                enrollment.setProgressPercentage(newProgress);

                // Lưu JSON
                enrollment.setCompletedContentIdsJson(objectMapper.writeValueAsString(completedContentIds));
                enrollmentRepository.save(enrollment);
            }

            // Trả về kết quả
            return PracticingExerciseResultDTO.builder()
                    .contentId(contentId)
                    .progressPercentage(enrollment.getProgressPercentage())
                    .audioUrl(objectMapper.readTree(content.getContentDataJson()).get("audioUrl").asText())
                    .message("Practice completed successfully")
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Error completing practicing exercise", e);
        }
    }

}
