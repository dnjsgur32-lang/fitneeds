package com.project.app.pass.repository;

import com.project.app.pass.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// 결제 데이터 접근 계층
// PAYMENT 테이블 CRUD 담당
// pass_trade에서 거래 완료 시 결제 정보 저장용
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
}