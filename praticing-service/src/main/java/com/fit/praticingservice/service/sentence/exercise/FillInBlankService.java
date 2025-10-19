package com.fit.praticingservice.service.sentence.exercise;

import com.fit.praticingservice.dto.FillInBlankQuestionDTO;
import com.fit.praticingservice.dto.request.exercise.FillInBlankRequest;
import com.fit.praticingservice.dto.response.exercise.FillInBlankResponse;
import com.fit.praticingservice.entity.Sentence;
import com.fit.praticingservice.repository.SentenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FillInBlankService {

    private final SentenceRepository sentenceRepository;

    // Các chức năng bài tập nâng cao hơn
    // Tạo fill-in-blank exercise
    // Hàm tạo Fill-in-the-blank
    public FillInBlankQuestionDTO createFillInBlank(Long sentenceId, String originalSentence) {
        String[] words = originalSentence.split("\\s+");
        if (words.length == 0) {
            return new FillInBlankQuestionDTO(sentenceId, originalSentence, originalSentence, Collections.emptyList());
        }

        Random random = new Random(Objects.requireNonNullElse(sentenceId, 0L));

        int blanksCount = Math.min(2, Math.max(1, words.length / 4));
        Set<Integer> blankIndexes = new LinkedHashSet<>();
        while (blankIndexes.size() < blanksCount) {
            int idx = random.nextInt(words.length);
            // tránh chọn từ quá ngắn
            if (words[idx].replaceAll("[^a-zA-Z']", "").length() > 2) blankIndexes.add(idx);
        }

        List<String> answerWords = new ArrayList<>();
        String[] qWords = Arrays.copyOf(words, words.length);
        for (int idx : blankIndexes) {
            // lưu đáp án không kèm dấu câu cuối
            String ans = words[idx].replaceAll("[.,!?;:]+$", "");
            answerWords.add(ans);
            qWords[idx] = "_____";
        }

        String questionSentence = String.join(" ", qWords);
        return new FillInBlankQuestionDTO(sentenceId, originalSentence, questionSentence, answerWords);
    }

    // Lấy câu fill-in-blank ngẫu nhiên
    public FillInBlankQuestionDTO getRandomFillInBlank() {
        List<Sentence> sentences = sentenceRepository.findAll();
        if (sentences.isEmpty()) throw new RuntimeException("No sentences available");

        Sentence randomSentence = sentences.get(new Random().nextInt(sentences.size()));
        return createFillInBlank(randomSentence.getId(),randomSentence.getEnglishSentence());
    }

    // Lấy câu fill-in-blank theo id câu
    public FillInBlankQuestionDTO getFillInBlankBySentenceId(Long sentenceId) {
        Sentence sentence = sentenceRepository.findById(sentenceId)
                .orElseThrow(() -> new RuntimeException("Sentence not found"));
        return createFillInBlank(sentenceId, sentence.getEnglishSentence());
    }


    // Check đáp án (user chỉ gửi các từ bị blank)
    public FillInBlankResponse checkUserAnswer(FillInBlankRequest request) {
        // Lấy câu từ DB
        Sentence sentence = sentenceRepository.findById(request.getSentenceId())
                .orElseThrow(() -> new RuntimeException("Sentence not found"));

        // Tạo Fill-in-the-blank deterministic theo sentenceId
        FillInBlankQuestionDTO fib = createFillInBlank(request.getSentenceId(), sentence.getEnglishSentence());

        List<String> correctWords = fib.getAnswerWords();
        List<String> userWords = request.getUserAnswers().stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        // Nếu số lượng từ không khớp → sai ngay
        boolean correct = correctWords.size() == userWords.size();

        if (correct) {
            // So khớp từng từ theo thứ tự sau normalizeToken
            for (int i = 0; i < correctWords.size(); i++) {
                String expected = normalizeToken(correctWords.get(i));
                String actual = normalizeToken(userWords.get(i));
                if (!expected.equals(actual)) {
                    correct = false;
                    break;
                }
            }
        }

        return new FillInBlankResponse(
                correct,
                sentence.getEnglishSentence(),
                sentence.getVietnameseTranslation()
        );
    }

    // Chuẩn hoá 1 từ: lowercase, chuyển đổi và bỏ toàn bộ dấu nháy, bỏ dấu câu đầu/cuối
    private String normalizeToken(String s) {
        if (s == null) return "";
        String x = s.trim()
                .toLowerCase(Locale.ROOT)
                .replace('’', '\'')
                .replace('‘', '\'');
        // bỏ nháy trong từ
        x = x.replace("'", "");
        // bỏ dấu câu đầu/cuối (.,!?;: và tương tự)
        x = x.replaceAll("^[\\p{Punct}]+|[\\p{Punct}]+$", "");
        return x;
    }

    private List<String> normalizeList(List<String> words) {
        return words.stream()
                .map(this::normalizeToken)
                .filter(w -> !w.isEmpty())
                .collect(Collectors.toList());
    }

    private Map<String, Long> multiset(List<String> words) {
        return words.stream().collect(Collectors.groupingBy(w -> w, Collectors.counting()));
    }

}
