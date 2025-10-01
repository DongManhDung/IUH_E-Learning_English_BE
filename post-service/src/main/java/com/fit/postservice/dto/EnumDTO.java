package com.fit.postservice.dto;

import lombok.*;

@Data
@AllArgsConstructor
@Getter
@Setter
@Builder
@NoArgsConstructor
public class EnumDTO {
    private String value;
    private String label;
}
