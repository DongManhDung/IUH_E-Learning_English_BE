package com.fit.paymentservice.repository;

import com.fit.paymentservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    List<Payment> findByUserId(UUID userId);
    List<Payment> findByCourseId(UUID courseId);

    Optional<Payment> findByTxnRef(String txnRef);

    Optional<Payment> findByOrderId(String orderId);
}
