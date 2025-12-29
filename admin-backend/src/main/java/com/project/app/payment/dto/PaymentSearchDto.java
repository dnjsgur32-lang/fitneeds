package com.project.app.payment.dto;

public record PaymentSearchDto(
        String status// 검색할 상태 (PENDING, PAID, CANCELED)
) {
}
