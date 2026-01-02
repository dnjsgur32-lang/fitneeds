package com.project.app.order.dto;

import lombok.Data;

@Data
public class PaymentRequestDto {
    private String userId;
    private Long prodId; // refId
    private String payTypeCode; // 카드/계좌이체/무통장입금 - 문자열로 전달
    private String payMethod; // PG사 등 추가 식별자
}

