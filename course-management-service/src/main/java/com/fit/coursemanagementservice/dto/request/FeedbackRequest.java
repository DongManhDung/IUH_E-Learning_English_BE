package com.fit.coursemanagementservice.dto.request;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class FeedbackRequest {
    private String feedbackText;
    private Integer rating;
    private List<String> tags; // ví dụ: "Nội dung tốt", "Đơn giản"
}
