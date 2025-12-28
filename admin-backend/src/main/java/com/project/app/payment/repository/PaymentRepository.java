package com.project.app.payment.repository;

import com.project.app.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    // 주문번호로 찾기 (승인 로직에서 사용)
    Optional<Payment> findByOrdNo(String ordNo);
}
