package com.project.app.market.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PassTradeTransactionDto {

    private Long tradeId;
    private Long postId;
    private String buyerUserId;
    private BigDecimal tradeAmt;
    private String sttsCd;
    private LocalDateTime regDt;
    private Integer buyQty;
    private Long paymentId;
}

