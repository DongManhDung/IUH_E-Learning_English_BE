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
    // Hàm tạo Fill-in-the-blank
    public FillInBlankQuestionDTO createFillInBlank(Long sentenceId, String originalSentence) {
        String[] words = originalSentence.split("\\s+");
        if (words.length == 0) {
            return new FillInBlankQuestionDTO(sentenceId, originalSentence, originalSentence, Collections.emptyList());
        }

        Random random = new Random(Objects.requireNonNullElse(sentenceId, 0L));

        // Số lượng blank: ít nhất 2, nhiều nhất 4 (tùy độ dài câu)
        int blanksCount = Math.min(4, Math.max(2, words.length / 4));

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
        FillInBlankQuestionDTO fib = createFillInBlank(randomSentence.getId(), randomSentence.getEnglishSentence());

        // Đảm bảo luôn có ít nhất 2 blank, nếu chưa đủ thì tạo lại
        while (fib.getAnswerWords().size() < 2) {
            fib = createFillInBlank(randomSentence.getId() + new Random().nextInt(1000),
                    randomSentence.getEnglishSentence());
        }

        return fib;
    }

    // Lấy câu fill-in-blank theo id câu
    public FillInBlankQuestionDTO getFillInBlankBySentenceId(Long sentenceId) {
        Sentence sentence = sentenceRepository.findById(sentenceId)
                .orElseThrow(() -> new RuntimeException("Sentence not found"));

        FillInBlankQuestionDTO fib = createFillInBlank(sentenceId, sentence.getEnglishSentence());

        // Đảm bảo luôn có ít nhất 2 blank
        while (fib.getAnswerWords().size() < 2) {
            fib = createFillInBlank(sentenceId + new Random().nextInt(1000),
                    sentence.getEnglishSentence());
        }

        return fib;
    }


    // Check đáp án (user chỉ gửi các từ bị blank)
    public FillInBlankResponse checkUserAnswer(FillInBlankRequest request) {
        Sentence sentence = sentenceRepository.findById(request.getSentenceId())
                .orElseThrow(() -> new RuntimeException("Sentence not found"));

        FillInBlankQuestionDTO fib = createFillInBlank(request.getSentenceId(), sentence.getEnglishSentence());

        // correctWords là danh sách đáp án theo thứ tự createFillInBlank đã lưu
        List<String> correctWords = fib.getAnswerWords();
        List<String> userWords = request.getUserAnswers().stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        // Normalize user words
        List<String> normalizedUser = normalizeList(userWords);

        // Rebuild expected words by locating blanks in questionSentence and taking words
        // from the original sentence at the same positions.
        String[] originalWords = sentence.getEnglishSentence().split("\\s+");
        String[] questionWords = fib.getQuestionSentence().split("\\s+");

        List<String> expectedByPosition = new ArrayList<>();
        for (int i = 0; i < Math.min(originalWords.length, questionWords.length); i++) {
            if ("_____".equals(questionWords[i])) {
                // remove trailing punctuation as in createFillInBlank
                String w = originalWords[i].replaceAll("[.,!?;:]+$", "");
                expectedByPosition.add(normalizeToken(w));
            }
        }

        boolean correct = false;

        // Nếu số lượng blank khớp số lượng user trả lời thì so sánh theo đúng thứ tự vị trí blank
        if (expectedByPosition.size() == normalizedUser.size()) {
            correct = true;
            for (int i = 0; i < expectedByPosition.size(); i++) {
                if (!expectedByPosition.get(i).equals(normalizedUser.get(i))) {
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
        x = x.replace("'", "");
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
