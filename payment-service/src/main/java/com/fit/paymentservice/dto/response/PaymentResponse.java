package com.fit.paymentservice.dto.response;

import com.fit.paymentservice.constant.PaymentMethod;
import com.fit.paymentservice.constant.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResponse {
    private UUID paymentId;
    private String orderId;
    private UUID userId;
    private UUID courseId;
    private PaymentStatus status;
    private BigDecimal amount;
    private String currency;
    private PaymentMethod paymentMethod;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String redirectUrl;
}
