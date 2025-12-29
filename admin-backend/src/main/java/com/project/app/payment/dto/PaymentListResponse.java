package com.project.app.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// MyBatis 조회 결과를 담을 레코드
public record PaymentListResponse(
        Long payId,           // 결제 ID
        String ordNo,         // 주문 번호
        String userName,      // 회원 이름 (조인해서 가져옴)
        String productName,   // 상품 이름 (조인해서 가져옴)
        BigDecimal payAmt,       // 결제 금액
        String status,        // 상태 (PENDING 등)
        LocalDateTime regDt   // 신청 일시
) {
}