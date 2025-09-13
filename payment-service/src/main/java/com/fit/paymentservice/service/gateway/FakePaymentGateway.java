package com.fit.paymentservice.service.gateway;

import com.fit.paymentservice.constant.PaymentStatus;
import com.fit.paymentservice.dto.request.PaymentRequest;
import com.fit.paymentservice.repository.PaymentGateway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@Qualifier("fakePayment")
public class FakePaymentGateway implements PaymentGateway {
    @Override
    public PaymentStatus pay(PaymentRequest request) {
        return switch (request.getPaymentMethod()) {
            case FAKE_CREDIT_CARD, FAKE_MOMO -> PaymentStatus.SUCCESS;
            case FAKE_BANK_TRANSFER -> PaymentStatus.FAILED;
            default -> PaymentStatus.FAILED;
        };
    }
}
