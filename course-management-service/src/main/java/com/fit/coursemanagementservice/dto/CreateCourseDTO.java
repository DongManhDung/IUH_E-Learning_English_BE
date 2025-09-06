package com.fit.coursemanagementservice.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateCourseDTO {
    private String title;
    private String description;
    private BigDecimal price;
    private UUID ownerId;
}
