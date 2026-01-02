package com.project.app.order.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PurchaseResponseDto {
    private Long payId;
    private String ordNo;
    private String sttsCd;
    private BigDecimal payAmt;
    private Long userPassId;
}

