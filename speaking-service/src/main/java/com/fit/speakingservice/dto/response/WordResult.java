package com.fit.speakingservice.dto.response;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class WordResult {
    private String word;
    private boolean correct;
    private String color; // thêm màu ở đây luôn cho nhanh
}
