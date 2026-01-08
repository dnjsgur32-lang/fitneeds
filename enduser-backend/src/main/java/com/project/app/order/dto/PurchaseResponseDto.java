package com.project.app.order.dto;

import java.math.BigDecimal;

import com.project.app.payment.entity.PaymentSttsCd;

/**
 * 구매 응답 DTO (Record 타입)
 */
public record PurchaseResponseDto(
    Long payId,
    String ordNo,
    PaymentSttsCd sttsCd,
    BigDecimal payAmt,
    Long userPassId
) {
}

