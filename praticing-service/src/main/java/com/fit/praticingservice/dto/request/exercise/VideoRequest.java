package com.fit.praticingservice.dto.request.exercise;

import com.fit.praticingservice.constant.Level;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VideoRequest {
    private String title;

    private String description;

    private String link;

    private Level level;

    private String category;

    private String duration;
}
