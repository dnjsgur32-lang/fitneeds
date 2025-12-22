package com.project.app.pass_trade.dto.request;

import lombok.Data;

// 거래 게시글 등록 요청 DTO
// 판매자가 이용권 판매 게시글 작성 시 전송하는 데이터
// PassTradeController에서 수신하여 Service로 전달
@Data
public class PassTradePostCreateRequest {
    
    // 판매할 이용권 ID
    private Long userPassId;
    
    // 판매 수량
    private Integer sellCount;
    
    // 개당 판매 가격
    private Integer pricePerUnit;
    
    // 게시글 제목
    private String title;
    
    // 게시글 내용
    private String content;
}