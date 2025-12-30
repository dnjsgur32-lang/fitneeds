package com.project.app.payment.dto;

import lombok.Data;

import java.time.LocalDateTime;

// 결제 응답 DTO
// 결제 처리 결과를 클라이언트에 전송하는 데이터
// 결제 준비 및 완료 시 사용
@Data
public class PaymentResponse {
    
    // 결제 ID
    private Long paymentId;
    
    // 결제자 사용자 ID
    private String userId;
    
    // 결제 금액
    private Integer amount;
    
    // 결제 수단
    private String paymentMethod;
    
    // 결제 상태
    private String paymentStatus;
    
    // 결제 설명
    private String description;
    
    // PG사 거래 ID
    private String pgTransactionId;
    
    // 등록일시
    private LocalDateTime regDt;

    // 이용권이름
    private String targetName;

    // 결제대상 id
    private Long targetId;

}