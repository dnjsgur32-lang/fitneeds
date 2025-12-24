package com.project.app.pass_trade.controller;

import com.project.app.pass_trade.dto.request.PassTradePostCreateRequest;
import com.project.app.pass_trade.dto.request.PassTradeRequest;
import com.project.app.pass_trade.dto.response.PassTradePostResponse;
import com.project.app.pass_trade.dto.response.PassTradeTransactionResponse;
import com.project.app.pass_trade.service.PassTradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 이용권 거래 컨트롤러
// 거래 게시글 등록, 거래 요청, 거래 완료 API 제공
// pass_trade 도메인의 핵심 진입점
@RestController
@RequestMapping("/api/pass-trade")
@RequiredArgsConstructor
public class PassTradeController {

    private final PassTradeService passTradeService;

    // 거래 게시글 등록
    // 판매자가 이용권 판매 게시글 작성 시 호출
    @PostMapping("/posts")
    public ResponseEntity<PassTradePostResponse> createTradePost(
            @RequestHeader("X-User-Id") String sellerId,
            @RequestBody PassTradePostCreateRequest request) {
        
        try {
            PassTradePostResponse response = passTradeService.createTradePost(sellerId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // 활성 거래 게시글 목록 조회
    @GetMapping("/posts")
    public ResponseEntity<List<PassTradePostResponse>> getTradePosts() {
        
        try {
            List<PassTradePostResponse> responses = passTradeService.getActiveTradePosts();
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // 거래 요청 (구매 시도)
    // 구매자가 특정 게시글에 대해 거래 요청 시 호출
    @PostMapping("/posts/{postId}/requests")
    public ResponseEntity<PassTradeTransactionResponse> requestTrade(
            @PathVariable Long postId,
            @RequestHeader("X-User-Id") String buyerId,
            @RequestBody PassTradeRequest request) {
        
        try {
            PassTradeTransactionResponse response = passTradeService.requestTrade(postId, buyerId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // 거래 완료 처리
    // 결제 성공 후 거래 완료 처리 시 호출
    @PostMapping("/posts/{postId}/transactions")
    public ResponseEntity<PassTradeTransactionResponse> completeTrade(
            @PathVariable Long postId,
            @RequestHeader("X-User-Id") String buyerId) {
        
        try {
            PassTradeTransactionResponse response = passTradeService.completeTrade(postId, buyerId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}