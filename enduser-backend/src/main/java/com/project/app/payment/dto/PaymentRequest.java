package com.project.app.payment.dto;

import lombok.Data;

// 결제 요청 DTO
// 결제 준비 시 전송하는 데이터
// pass_trade에서 거래 완료 시 생성하여 전달
@Data
public class PaymentRequest {
    
    // 결제자 사용자 ID
    private String userId;
    
    // 결제 금액
    private Integer amount;
    
    // 결제 수단
    private String paymentMethod;
    
    // 결제 설명
    private String description;
}