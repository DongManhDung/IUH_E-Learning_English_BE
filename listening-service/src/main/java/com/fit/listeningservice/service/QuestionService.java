package com.fit.listeningservice.service;

import com.fit.listeningservice.constant.QuestionLevel;
import com.fit.listeningservice.dto.ConversationDTO;
import com.fit.listeningservice.dto.PartDTO;
import com.fit.listeningservice.dto.QuestionDTO;
import com.fit.listeningservice.dto.quizDTO.request.QuestionUpdateRequest;
import com.fit.listeningservice.entity.Conversation;
import com.fit.listeningservice.entity.Question;
import com.fit.listeningservice.entity.Test;
import com.fit.listeningservice.repository.ConversationRepository;
import com.fit.listeningservice.repository.QuestionRepository;
import com.fit.listeningservice.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final ConversationRepository conversationRepository;
    private final TestRepository testRepository;
    private final OpenAIService openAIService;

    //Lấy danh sách ngẫu nhiên câu hỏi theo part và số lượng người dùng chọn
    public Object getRandomQuestions(String part, int limit) {
        Random rand = new Random();

        // Part 1/2: câu độc lập
        if (part.equals("part-1-photos") || part.equals("part-2-question-response")) {
            List<Question> questions = questionRepository.findQuestionByPart(part)
                    .stream()
                    .filter(q -> q.getConversation().getTest().getPartContainer().getPart().equalsIgnoreCase(part))
                    .collect(Collectors.toList());

            if (questions.isEmpty()) {
                throw new RuntimeException("No questions found for part " + part);
            }

            Collections.shuffle(questions);
            return questions.stream().limit(limit).map(q -> {
                QuestionDTO dto = new QuestionDTO();
                dto.setId(q.getId());
                dto.setPart(q.getConversation().getTest().getPart());
                dto.setQuestionText(q.getQuestionText());
                dto.setAudioUrl(q.getAudioUrl());
                dto.setImageUrl(q.getImageUrl());
                dto.setQuestionLevel(q.getQuestionLevel());
                dto.setChoices(q.getChoices());
                dto.setCorrectAnswer(q.getCorrectAnswer());
                dto.setExplanation(q.getExplanation());
                dto.setTranscript(q.getTranscript());
                dto.setTranslation(q.getTranslation());
                return dto;
            }).toList();

            // Part 3/4: câu trong conversation, nhóm theo 3 câu
        } else if (part.equals("part-3-conversations") || part.equals("part-4-short-talks")) {
            // Lấy tất cả conversation của part
            List<Conversation> conversations = testRepository.findAll()
                    .stream()
                    .filter(t -> t.getPartContainer().getPart().equalsIgnoreCase(part))
                    .flatMap(t -> t.getConversations().stream())
                    .collect(Collectors.toList());

            if (conversations.isEmpty()) {
                throw new RuntimeException("No conversations found for part " + part);
            }

            Collections.shuffle(conversations);

            int groupCount = Math.min(conversations.size(), (int) Math.ceil(limit / 3.0));
            List<Conversation> selectedGroups = conversations.subList(0, groupCount);

            List<ConversationDTO> result = new ArrayList<>();
            for (Conversation conv : selectedGroups) {
                List<QuestionDTO> questionDTOs = conv.getQuestions().stream().map(q -> {
                    QuestionDTO dto = new QuestionDTO();
                    dto.setId(q.getId());
                    dto.setPart(q.getConversation().getTest().getPart());
                    dto.setQuestionText(q.getQuestionText());
                    dto.setAudioUrl(q.getAudioUrl());
                    dto.setImageUrl(q.getImageUrl());
                    dto.setQuestionLevel(q.getQuestionLevel());
                    dto.setChoices(q.getChoices());
                    dto.setCorrectAnswer(q.getCorrectAnswer());
                    dto.setExplanation(q.getExplanation());
                    dto.setTranscript(q.getTranscript());
                    dto.setTranslation(q.getTranslation());
                    return dto;
                }).toList();

                result.add(new ConversationDTO(conv.getConversationName(), conv.getAudioUrl(), questionDTOs));
            }

            return result;

        } else {
            throw new RuntimeException("Part not supported");
        }
    }

    // Tìm question by id
    public Question findById(Long questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + questionId));
    }

    // Chức năng này dành cho khách, giới hạn 15 câu để test
    // Lấy danh sách toàn bộ câu hỏi theo level, part, test của người dùng chọn
    public Object getQuestionsByLevelAndPartGuest(QuestionLevel level, String part, int limit) {
        // Part 1/2: random từng câu
        if (part.equals("part-1-photos") || part.equals("part-2-question-response")) {
            List<Question> questions = questionRepository.findQuestionsByPartAndLevel(part, level);
            if (questions.isEmpty()) {
                throw new RuntimeException("No questions found for part " + part + " and level " + level);
            }

            Collections.shuffle(questions);
            return questions.stream()
                    .limit(limit)
                    .map(this::toQuestionDTO)
                    .toList();

            // Part 3/4: random theo nhóm conversation
        } else if (part.equals("part-3-conversations") || part.equals("part-4-short-talks")) {
            List<Conversation> conversations = conversationRepository.findByPart(part);

            if (conversations.isEmpty()) {
                throw new RuntimeException("No conversations found for part " + part + " and level " + level);
            }

            Collections.shuffle(conversations);

            // Mỗi group ~ 3 câu, tính số group cần lấy
            int groupCount = Math.min(conversations.size(), (int) Math.ceil(limit / 3.0));
            List<Conversation> selectedGroups = conversations.subList(0, groupCount);

            List<ConversationDTO> result = new ArrayList<>();
            int totalQuestions = 0;

            for (Conversation conv : conversations) {
                List<QuestionDTO> questionDTOs = conv.getQuestions().stream()
                        .filter(q -> q.getQuestionLevel() == level)
                        .map(this::toQuestionDTO)
                        .toList();

                if (!questionDTOs.isEmpty() && totalQuestions < limit) {
                    result.add(new ConversationDTO(conv.getConversationName(), conv.getAudioUrl(), questionDTOs));
                    totalQuestions += questionDTOs.size();
                }

                if (totalQuestions >= limit) break;
            }
            return result;
        }

        throw new RuntimeException("Part not supported: " + part);
    }


    // Dành cho user đã đăng ký, không giới hạn số lượng câu hỏi
    // Lấy danh sách toàn bộ câu hỏi theo level, part, test của người dùng chọn
    public Object getAllQuestionsByLevelAndPartAndTest(QuestionLevel level, String part, Long testId) {
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found with id " + testId));

        // Part 1/2: trả về toàn bộ question
        if (part.equals("part-1-photos") || part.equals("part-2-question-response")) {
            List<Question> questions = questionRepository.findQuestionsByTestAndPartAndLevel(testId, part, level);
            if (questions.isEmpty()) {
                throw new RuntimeException("No questions found for part " + part + " and level " + level);
            }
            return questions.stream()
                    .map(this::toQuestionDTO)
                    .toList();

            // Part 3/4: trả về toàn bộ conversation kèm question theo level
        } else if (part.equals("part-3-conversations") || part.equals("part-4-short-talks")) {
            List<Conversation> conversations = test.getConversations().stream()
                    .filter(c -> c.getTest().getPartContainer().getPart().equalsIgnoreCase(part))
                    .collect(Collectors.toList());

            if (conversations.isEmpty()) {
                throw new RuntimeException("No conversations found for part " + part + " and level " + level);
            }

            List<ConversationDTO> result = new ArrayList<>();
            for (Conversation conv : conversations) {
                List<QuestionDTO> questionDTOs = conv.getQuestions().stream()
                        .filter(q -> q.getQuestionLevel() == level)
                        .map(this::toQuestionDTO)
                        .toList();

                if (!questionDTOs.isEmpty()) {
                    result.add(new ConversationDTO(conv.getConversationName(), conv.getAudioUrl(), questionDTOs));
                }
            }
            return result;
        }

        throw new RuntimeException("Part not supported: " + part);
    }

    // Dành cho học viên đã đăng ký
    // Lấy tất cả các question theo part name
    public List<QuestionDTO> getAllQuestionsByPart(String part) {
        List<Question> questions = questionRepository.findAllByPart(part);
        return questions.stream()
                .map(this::toQuestionDTO)
                .toList();
    }

    // Dành cho học viên đã đăng ký
    // Lấy tất cả các question theo part name và testId
    // Nếu là part 1 và 2 thì lấy câu lẻ, nếu là part 3 và 4 nhóm theo conversation
    public Object getAllQuestionsByPartAndTest(String part, Long testId) {
        // Part 1/2: câu độc lập
        if (part.equals("part-1-photos") || part.equals("part-2-question-response")) {
            List<Question> questions = questionRepository.findQuestionsByTestAndPart(part,testId);
            return questions.stream()
                    .map(this::toQuestionDTO)
                    .toList();

            // Part 3/4: câu trong conversation, nhóm theo 3 câu
        } else if (part.equals("part-3-conversations") || part.equals("part-4-short-talks")) {
            Test test = testRepository.findById(testId)
                    .orElseThrow(() -> new RuntimeException("Test not found with id " + testId));

            List<Conversation> conversations = test.getConversations().stream()
                    .filter(c -> c.getTest().getPartContainer().getPart().equalsIgnoreCase(part))
                    .collect(Collectors.toList());

            List<ConversationDTO> result = new ArrayList<>();
            for (Conversation conv : conversations) {
                List<QuestionDTO> questionDTOs = conv.getQuestions().stream()
                        .map(this::toQuestionDTO)
                        .toList();

                result.add(new ConversationDTO(conv.getConversationName(), conv.getAudioUrl(), questionDTOs));
            }
            return result;

        } else {
            throw new RuntimeException("Part not supported");
        }
    }



    //Lấy danh sách ngẫu nhiên câu hỏi theo level và số lượng người dùng chọn, chia đều các part
    public List<PartDTO> getRandomQuestionsByLevel(QuestionLevel questionLevel, int limit) {
        String[] parts = {"part-1-photos", "part-2-question-response", "part-3-conversations", "part-4-short-talks"};

        int perPart = limit / parts.length;
        int remainder = limit % parts.length;

        List<PartDTO> result = new ArrayList<>();
        Random rand = new Random();

        for (int i = 0; i < parts.length; i++) {
            int count = perPart + (i < remainder ? 1 : 0);
            String partName = parts[i];

            PartDTO partDTO = new PartDTO();
            partDTO.setPartName(partName);

            if (partName.equals("part-1-photos") || partName.equals("part-2-question-response")) {
                // Part 1/2: câu độc lập
                List<Question> questions = questionRepository.findQuestionsByPartAndLevel(partName, questionLevel);
                Collections.shuffle(questions);

                List<QuestionDTO> questionDTOS = questions.stream()
                        .limit(count)
                        .map(q -> {
                            QuestionDTO dto = new QuestionDTO();
                            dto.setId(q.getId());
                            dto.setQuestionText(q.getQuestionText());
                            dto.setAudioUrl(q.getAudioUrl());
                            dto.setImageUrl(q.getImageUrl());
                            dto.setQuestionLevel(q.getQuestionLevel());
                            dto.setChoices(q.getChoices());
                            dto.setCorrectAnswer(q.getCorrectAnswer());
                            dto.setExplanation(q.getExplanation());
                            dto.setTranscript(q.getTranscript());
                            dto.setTranslation(q.getTranslation());
                            return dto;
                        }).toList();

                partDTO.setQuestions(questionDTOS);

            } else if (partName.equals("part-3-conversations") || partName.equals("part-4-short-talks")) {
                // Part 3/4: random theo nhóm Conversation
                List<Conversation> conversations = testRepository.findAll()
                        .stream()
                        .filter(t -> t.getPartContainer().getPart().equalsIgnoreCase(partName))
                        .flatMap(t -> t.getConversations().stream())
                        .collect(Collectors.toList());

                Collections.shuffle(conversations);
                int groupCount = Math.min(conversations.size(), (int) Math.ceil(count / 3.0));
                List<Conversation> selectedGroups = conversations.subList(0, groupCount);

                List<QuestionDTO> questionDTOS = new ArrayList<>();
                for (Conversation conv : selectedGroups) {
                    conv.getQuestions().forEach(q -> {
                        QuestionDTO dto = new QuestionDTO();
                        dto.setId(q.getId());
                        dto.setQuestionText(q.getQuestionText());
                        dto.setAudioUrl(q.getAudioUrl());
                        dto.setImageUrl(q.getImageUrl());
                        dto.setQuestionLevel(q.getQuestionLevel());
                        dto.setChoices(q.getChoices());
                        dto.setCorrectAnswer(q.getCorrectAnswer());
                        dto.setExplanation(q.getExplanation());
                        dto.setTranscript(q.getTranscript());
                        dto.setTranslation(q.getTranslation());
                        questionDTOS.add(dto);
                    });
                }
                partDTO.setQuestions(questionDTOS);
            }

            result.add(partDTO);
        }

        Collections.shuffle(result);
        return result;
    }

    //Tạo gợi ý đáp án cho câu hỏi đang làm thông minh, dựa vào câu hỏi, đáp án và script
    public String generateHint(String transcript, String imageUrl, String audioUrl) {
        return openAIService.generateHint(transcript, imageUrl, audioUrl);
    }

    //Gợi ý các từ vựng quan trọng của 1 questionId nào đó
    public List<String> getImportantWords(Long questionId) {
        Question q = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with id " + questionId));

        if (q.getTranscript() == null || q.getTranscript().isEmpty()) return Collections.emptyList();

        String transcript = q.getTranscript().toLowerCase();

        //Tách các từ, loại bỏ ký tự đặc biệt
        String[] words = transcript.split("\\W+");

        //Loại bỏ stop words cơ bản
        List<String> stopWords = Arrays.asList(
                "the", "a", "an", "of", "in", "on", "at", "to", "for", "is", "are", "was", "were", "will", "has", "have", "had",
                "and", "or", "but", "she", "he", "it", "they", "we", "you", "i"
        );

        //Đếm tần suất xuất hiện của các từ còn lại
        Map<String, Integer> freqMap = new HashMap<>();
        for (String w : words) {
            if (!stopWords.contains(w) && w.length() > 1) {
                freqMap.put(w, freqMap.getOrDefault(w, 0) + 1);
            }
        }

        //Sắp xếp theo tần suất giảm dần và lấy top 3 từ
        return freqMap.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();
    }

    // Chỉnh sửa 1 question
    public QuestionDTO updateQuestion(Long id, QuestionUpdateRequest request) {
        Question q = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        if (request.getQuestionText() != null) q.setQuestionText(request.getQuestionText());
        if (request.getAudioUrl() != null) q.setAudioUrl(request.getAudioUrl());
        if (request.getImageUrl() != null) q.setImageUrl(request.getImageUrl());
        if (request.getQuestionLevel() != null) {
            q.setQuestionLevel(request.getQuestionLevel());
        }
        if (request.getChoices() != null && !request.getChoices().isEmpty()) q.setChoices(request.getChoices());
        if (request.getCorrectAnswer() != null) q.setCorrectAnswer(request.getCorrectAnswer());
        if (request.getExplanation() != null) q.setExplanation(request.getExplanation());
        if (request.getTranscript() != null) q.setTranscript(request.getTranscript());
        if (request.getTranslation() != null) q.setTranslation(request.getTranslation());

        if (request.getConversationId() != null) {
            Conversation conv = conversationRepository.findById(request.getConversationId())
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));
            q.setConversation(conv);
        }

        questionRepository.save(q);

        return toQuestionDTO(q);
    }

    private QuestionDTO toQuestionDTO(Question q) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(q.getId());
        dto.setQuestionText(q.getQuestionText());
        dto.setAudioUrl(q.getAudioUrl());
        dto.setImageUrl(q.getImageUrl());
        dto.setQuestionLevel(q.getQuestionLevel());
        dto.setChoices(q.getChoices());
        dto.setCorrectAnswer(q.getCorrectAnswer());
        dto.setExplanation(q.getExplanation());
        dto.setTranscript(q.getTranscript());
        dto.setTranslation(q.getTranslation());
        return dto;
    }

    // Tìm kiếm question by id
    public QuestionDTO getQuestionById(Long id) {
        Question q = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found with id " + id));

        return toQuestionDTO(q);
    }

    // Xóa 1 question
    public void deleteQuestion(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new RuntimeException("Question not found with id " + id);
        }
        questionRepository.deleteById(id);
    }

    // All questions
    public List<QuestionDTO> getAllQuestions() {
        return questionRepository.findAll().stream()
                .map(this::toQuestionDTO)
                .collect(Collectors.toList());
    }

}
