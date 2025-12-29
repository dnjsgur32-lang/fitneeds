package com.project.app.pass_trade.controller;

import com.project.app.pass_trade.dto.response.PassTradeTransactionResponse;
import com.project.app.pass_trade.dto.request.PassTradePostCreateRequest;
import com.project.app.pass_trade.dto.request.PassTradeBuyRequest;
import com.project.app.pass_trade.dto.response.PassTradePostResponse;
import com.project.app.pass_trade.service.PassTradeService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 이용권 거래 컨트롤러
// 거래 게시글 등록/조회, 즉시 구매 API 제공
// 총 금액 기준 설계, pricePerUnit 개념 제거
@RestController
@RequestMapping("/api/pass-trade")
@RequiredArgsConstructor
public class PassTradeController {

    private final PassTradeService passTradeService;

    // 거래 게시글 등록
    @Operation(summary = "거래 게시글 등록", description = "이용권 판매를 위한 거래 게시글을 등록합니다.")
    @PostMapping("/posts")
    public ResponseEntity<PassTradePostResponse> createTradePost(
            @RequestHeader("Authorization") String authorization,
            @RequestBody PassTradePostCreateRequest request) {
        
        try {
            String sellerId = extractUserIdFromAuth(authorization);
            PassTradePostResponse response = passTradeService.createTradePost(sellerId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // 활성 거래 게시글 목록 조회
    @Operation(summary = "거래 게시글 목록 조회", description = "판매 중인 이용권 거래 게시글 목록을 조회합니다.")
    @GetMapping("/posts")
    public ResponseEntity<List<PassTradePostResponse>> getTradePosts() {
        
        try {
            List<PassTradePostResponse> responses = passTradeService.getActiveTradePosts();
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // 즉시 구매 처리 (tradeCount를 Request Body로 받음)
    @Operation(summary = "이용권 즉시 구매", description = "게시된 이용권을 즉시 구매하여 거래를 완료합니다.")
    @PostMapping("/posts/{postId}/buy")
    public ResponseEntity<PassTradeTransactionResponse> buyTrade(
            @PathVariable Long postId,
            @RequestHeader("Authorization") String authorization,
            @RequestBody PassTradeBuyRequest request) {
        
        try {
            String buyerId = extractUserIdFromAuth(authorization);
            PassTradeTransactionResponse response = passTradeService.buyTrade(postId, buyerId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Authorization 헤더에서 사용자 ID 추출
    private String extractUserIdFromAuth(String authorization) {
        // TODO: JWT 토큰 파싱하여 사용자 ID 추출
        return authorization.replace("Bearer ", "");
    }
}