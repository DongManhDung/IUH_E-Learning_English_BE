package com.fit.speakingservice.dto;

import com.fit.speakingservice.constant.Level;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TopicDTO {
    private String topicName;
    private String topicUrl;
    private String videoTitle;
    private String videoUrl;
    private Level level;
}
