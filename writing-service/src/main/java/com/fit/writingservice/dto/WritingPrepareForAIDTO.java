package com.fit.writingservice.dto;

import com.fit.writingservice.constant.Level;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WritingPrepareForAIDTO {
    private String title;
    private String requirement;
    private Level level;
    private String urlImage;
    private String userContent;
}
