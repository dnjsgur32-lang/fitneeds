package com.project.app.order.dto;

import java.math.BigDecimal;

import com.project.app.payment.entity.PaymentSttsCd;

/**
 * 주문 결제 응답 DTO (Record 타입)
 */
public record PaymentResponseDto(
    Long payId,
    String ordNo,
    PaymentSttsCd sttsCd,
    BigDecimal payAmt
) {
}

