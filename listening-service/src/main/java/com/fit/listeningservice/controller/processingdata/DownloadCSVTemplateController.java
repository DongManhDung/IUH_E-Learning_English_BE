package com.fit.listeningservice.controller.processingdata;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/listening-service/api/template")
@RequiredArgsConstructor
public class DownloadCSVTemplateController {

//    Tải file CSV mẫu
    @GetMapping("/listening-csv-template-download")
    public void downloadCsvTemplate(HttpServletResponse response) throws IOException {
        String filename = "listening_4part_template.csv";
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
        String header = "partName,testTitle,conversationName,conversationAudioUrl," +
                "questionText,questionAudioUrl,imageUrl,questionLevel,choices,correctAnswer,explanation,transcript,translation\n";
        String exampleLines =
                "part-1-photos,Test 1,Conversation 1,https://example.com/audio1.mp3," +
                        "What is the man doing?,https://example.com/q1.mp3,https://example.com/img1.png,BEGINNER,A;B;C;D,A,The man is fishing.,The man is fishing.,Người đàn ông đang câu cá.\n" +
                        "part-2-question-response,Test 1,Conversation 1,https://example.com/audio2.mp3," +
                        "Where is the woman going?,https://example.com/q2.mp3,https://example.com/img2.png,BEGINNER,A;B;C;D,B,The woman is going to the office.,The woman is going to the office.,Người phụ nữ đang đi đến văn phòng.\n" +
                        "part-3-conversation,Test 1,Conversation 1,https://example.com/audio3.mp3," +
                        "What are they discussing?,https://example.com/q3.mp3,https://example.com/img3.png,INTERMEDIATE,A;B;C;D,C,They are discussing the project.,They are discussing the project.,Họ đang thảo luận về dự án.\n" +
                        "part-4-talk,Test 1,Conversation 1,https://example.com/audio4.mp3," +
                        "What is the main topic?,https://example.com/q4.mp3,https://example.com/img4.png,INTERMEDIATE,A;B;C;D,D,The talk is about marketing strategies.,The talk is about marketing strategies.,Bài nói về chiến lược tiếp thị.\n";

        response.getWriter().write(header);
        response.getWriter().write(exampleLines);
        response.getWriter().flush();
        response.getWriter().close();
    }
}
