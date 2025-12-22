package com.project.app.pass.dto.request;

import lombok.Data;

// 이용권 생성 요청 DTO
// 클라이언트에서 이용권 구매 시 전송하는 데이터
// UserPassController에서 수신하여 Service로 전달
@Data
public class UserPassCreateRequest {
    
    // 이용권을 구매할 사용자 ID
    private String userId;
    
    // 구매할 이용권 상품 ID
    private Long productId;
    
    // 구매할 이용권 수량
    private Integer initialCount;
}