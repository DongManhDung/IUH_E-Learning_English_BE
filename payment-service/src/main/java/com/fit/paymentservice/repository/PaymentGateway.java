package com.fit.paymentservice.repository;

import com.fit.paymentservice.constant.PaymentStatus;
import com.fit.paymentservice.dto.request.PaymentRequest;

public interface PaymentGateway {
    PaymentStatus pay(PaymentRequest request);
}
