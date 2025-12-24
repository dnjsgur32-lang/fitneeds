package com.project.app.pass_trade.dto.response;

import com.project.app.pass_trade.domain.TradeStatus;
import lombok.Data;

import java.time.LocalDateTime;

// 거래 게시글 응답 DTO
// 거래 게시글 정보를 클라이언트에 전송하는 데이터
// 목록 조회 및 상세 조회에서 사용
@Data
public class PassTradePostResponse {
    
    // 게시글 ID
    private Long postId;
    
    // 판매자 ID
    private String sellerId;
    
    // 판매 대상 이용권 ID
    private Long userPassId;
    
    // 판매 수량
    private Integer sellCount;
    
    // 개당 가격
    private Integer pricePerUnit;
    
    // 게시글 제목
    private String title;
    
    // 게시글 내용
    private String content;
    
    // 거래 상태
    private TradeStatus tradeStatus;
    
    // 등록일시
    private LocalDateTime regDt;
    
    // 수정일시
    private LocalDateTime updDt;
}