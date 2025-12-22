package com.project.app.pass_trade.dto.request;

import lombok.Data;

// 거래 요청 DTO
// 구매자가 거래 요청 시 전송하는 데이터
// 구매할 수량 정보 포함
@Data
public class PassTradeRequest {
    
    // 구매할 수량
    private Integer tradeCount;
}