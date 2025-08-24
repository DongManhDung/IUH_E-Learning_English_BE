package com.fit.praticingservice.dto.request;

import com.fit.praticingservice.constant.Level;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VideoRequest {
    private String title;
    private String description;
    private String link;
    private Level level;
    private String category;
    private String duration;
    private String videoUrl;
    private String imageThumbnailUrl;
}
