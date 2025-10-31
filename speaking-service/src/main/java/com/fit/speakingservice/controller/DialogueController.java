package com.fit.speakingservice.controller;

import com.fit.speakingservice.dto.DialogueDTO;
import com.fit.speakingservice.dto.response.AnswerResultDTO;
import com.fit.speakingservice.entity.Dialogue;
import com.fit.speakingservice.service.DialogueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/speaking-service/api/dialogues")
@RequiredArgsConstructor
public class DialogueController {
    private final DialogueService dialogueService;

    // Lấy danh sách dialogue theo topicId
    @GetMapping("/get-dialogue-by-topic/{topicId}")
    public ResponseEntity<List<Dialogue>> getDialoguesByTopic(@PathVariable Long topicId) {
        return ResponseEntity.ok(dialogueService.getDialoguesByTopic(topicId));
    }

    // Lấy chi tiết dialogue theo dialogueId
    @GetMapping("/{dialogueId}")
    public ResponseEntity<Dialogue> getDialogueById(@PathVariable("dialogueId") Long dialogueId) {
        return ResponseEntity.ok(dialogueService.getDialogueById(dialogueId));
    }

    // Tạo mới một dialogue theo DTO
    @PostMapping("/create-dialogue/{topicId}")
    public ResponseEntity<Dialogue> createDialogue(@PathVariable("topicId") Long topicId,
                                                   @RequestBody DialogueDTO dialogue) {
        return ResponseEntity.ok(dialogueService.createDialogue(topicId, dialogue));
    }

    // Cập nhật một dialogue theo DTO
    @PutMapping("/update-dialogue/{dialogueId}")
    public ResponseEntity<Dialogue> updateDialogue(@PathVariable("dialogueId") Long dialogueId,
                                                   @RequestBody DialogueDTO dialogue) {
        return ResponseEntity.ok(dialogueService.updateDialogue(dialogueId, dialogue));
    }

    // Xóa một dialogue theo dialogueId
    @DeleteMapping("/delete-dialogue/{dialogueId}")
    public ResponseEntity<Void> deleteDialogue(@PathVariable("dialogueId") Long dialogueId) {
        dialogueService.deleteDialogue(dialogueId);
        return ResponseEntity.noContent().build();
    }

    // Lấy ngẫu nhiên một dialogue từ một topic được chọn
    @GetMapping("/random-dialogue-by-topic")
    public ResponseEntity<Dialogue> getRandomDialogueByTopicName(@RequestParam("topicName") String topicName) {
        return ResponseEntity.ok(dialogueService.getRandomDialogueByTopicName(topicName));
    }

    // Tập nói theo dialogueId đã được random ở trên, người dùng upload file audio họ nói lên,
    // Sau đó sử dụng AssemblyAI để kiểm tra + trả về kết quả chi tiết
    @PostMapping("/answer-random-dialogue-by-topic/{dialogueId}")
    public ResponseEntity<AnswerResultDTO> answerDialogue(
            @PathVariable("dialogueId") Long dialogueId,
            @RequestParam("file") MultipartFile audioFile
    ) {
        if (audioFile.isEmpty()) {
            throw new RuntimeException("File audio không được trống");
        }

        // Log để theo dõi loại file từ các thiết bị
        String contentType = audioFile.getContentType();
        String filename = audioFile.getOriginalFilename();
        System.out.println("Upload from client => contentType: " + contentType + ", filename: " + filename);

        // Chấp nhận audio/* hoặc video/* (webm, mp4)
        if (contentType != null && !(contentType.startsWith("audio/") || contentType.startsWith("video/"))) {
            throw new RuntimeException("Chỉ hỗ trợ file âm thanh/video có audio track");
        }

        // Validate extension fallback
        if (filename != null && !(filename.endsWith(".mp3") || filename.endsWith(".wav")
                || filename.endsWith(".m4a") || filename.endsWith(".aac")
                || filename.endsWith(".ogg") || filename.endsWith(".webm")
                || filename.endsWith(".mp4") || filename.endsWith(".3gp")
                || filename.endsWith(".caf"))) {
            throw new RuntimeException("Định dạng file không hợp lệ. Hỗ trợ: mp3, wav, m4a, aac, ogg, webm, mp4, 3gp, caf");
        }

        AnswerResultDTO result = dialogueService.processAnswer(dialogueId, audioFile);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/transcribe-audio")
    public ResponseEntity<String> transcribeAudio(@RequestParam("file") MultipartFile audioFile) {
        try {
            String transcript = dialogueService.uploadAndTranscribeAudio(audioFile);
            return ResponseEntity.ok(transcript);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi khi xử lý file: " + e.getMessage());
        }
    }
}
