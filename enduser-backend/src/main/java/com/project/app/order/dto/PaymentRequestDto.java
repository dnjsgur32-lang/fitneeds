package com.project.app.order.dto;

import com.project.app.payment.entity.PaymentPayMethod;
import com.project.app.payment.entity.PaymentPayTypeCd;

/**
 * 주문 결제 요청 DTO (Record 타입)
 */
public record PaymentRequestDto(
    String userId,
    Long prodId, // refId로 사용: (이용권결제일때는 이용권상품ID 등)

    /**
     * payTypeCd:
     * - 결제 유형 코드 (Enum)
     * - 예: PASS_PURCHASE, SCHEDULE_RESERVATION, PASS_TRADE
     * - 서비스에서 결제의 비즈니스 컨텍스트를 구분하는 데 사용됩니다.
     */
    PaymentPayTypeCd payTypeCd,

    /**
     * payMethod:
     * - 결제 수단 (Enum)
     * - 예: CARD, REMITTANCE, POINT, PASS
     */
    PaymentPayMethod payMethod
) {
}
