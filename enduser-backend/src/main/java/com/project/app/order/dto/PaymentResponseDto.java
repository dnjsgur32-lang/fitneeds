package com.project.app.order.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResponseDto {
    private Long payId;
    private String ordNo;
    private String sttsCd;
    private BigDecimal payAmt;
}

