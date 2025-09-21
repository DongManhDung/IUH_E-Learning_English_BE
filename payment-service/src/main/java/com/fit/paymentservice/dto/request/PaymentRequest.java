package com.fit.paymentservice.dto.request;

import com.fit.paymentservice.constant.PaymentMethod;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentRequest {
    private UUID userId;
    private UUID courseId;
    private BigDecimal amount;
    private String currency;
    private PaymentMethod paymentMethod;
    private String redirectUrl;
    private String ipAddress;
    private String txnRef;
    private String orderId;
}
