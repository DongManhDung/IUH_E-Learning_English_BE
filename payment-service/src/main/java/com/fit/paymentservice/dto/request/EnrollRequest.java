package com.fit.paymentservice.dto.request;

import lombok.*;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class EnrollRequest {
    private UUID userId;
    private UUID courseId;
}
