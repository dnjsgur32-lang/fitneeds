package com.project.app.order.dto;

import lombok.Data;

@Data
public class PaymentRequestDto {
    private String userId;
    private Long prodId; // refId로 사용: (이용권결제일때는 이용권상품ID 등)

    /**
     * payTypeCode:
     * - 결제 유형 코드
     * - 예: "PASS_PAYMENT"(이용권결제), "SINGLE_PAYMENT"(단건결제), "PASS_TRADE"(이용권거래)
     * - 서비스에서 결제의 비즈니스 컨텍스트를 구분하는 데 사용됩니다.
     */
    private String payTypeCode;

    /**
     * payMethod:
     * - 결제 수단
     * - 예: "CARD", "BANK_TRANSFER", "VIRTUAL_ACCOUNT"(무통장입금) 등
     */
    private String payMethod;
}
