package com.project.app.pass_trade_transaction.controller;

import com.project.app.pass_trade.dto.response.PassTradeTransactionResponse;
import com.project.app.pass_trade_transaction.service.PassTradeTransactionService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 거래 내역 조회 전용 컨트롤러
// 거래 내역 목록/상세 조회 API 제공
// pass_trade_transaction 도메인의 조회 전용 진입점
@RestController
@RequestMapping("/api/pass-trade-transactions")
@RequiredArgsConstructor
public class PassTradeTransactionController {

    private final PassTradeTransactionService transactionService;

    // 내 거래 전체 조회
    @Operation(summary = "내 거래 내역 조회", description = "사용자의 모든 거래 내역을 조회합니다.")
    @GetMapping
    public ResponseEntity<List<PassTradeTransactionResponse>> getAllTransactions(
            @RequestHeader("Authorization") String authorization) {
        String userId = extractUserIdFromAuth(authorization);
        List<PassTradeTransactionResponse> transactions = transactionService.getAllTransactions(userId);
        return ResponseEntity.ok(transactions);
    }

    // 거래 단건 조회
    @Operation(summary = "거래 상세 조회", description = "특정 거래의 상세 정보를 조회합니다.")
    @GetMapping("/{transactionId}")
    public ResponseEntity<PassTradeTransactionResponse> getTransaction(
            @PathVariable Long transactionId) {
        return transactionService.getTransaction(transactionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 내가 판매한 거래 내역
    @Operation(summary = "판매 거래 내역 조회", description = "사용자가 판매한 거래 내역만 조회합니다.")
    @GetMapping("/sell")
    public ResponseEntity<List<PassTradeTransactionResponse>> getSellTransactions(
            @RequestHeader("Authorization") String authorization) {
        String userId = extractUserIdFromAuth(authorization);
        List<PassTradeTransactionResponse> transactions = transactionService.getSellTransactions(userId);
        return ResponseEntity.ok(transactions);
    }

    // 내가 구매한 거래 내역
    @Operation(summary = "구매 거래 내역 조회", description = "사용자가 구매한 거래 내역만 조회합니다.")
    @GetMapping("/buy")
    public ResponseEntity<List<PassTradeTransactionResponse>> getBuyTransactions(
            @RequestHeader("Authorization") String authorization) {
        String userId = extractUserIdFromAuth(authorization);
        List<PassTradeTransactionResponse> transactions = transactionService.getBuyTransactions(userId);
        return ResponseEntity.ok(transactions);
    }

    // Authorization 헤더에서 사용자 ID 추출
    private String extractUserIdFromAuth(String authorization) {
        // TODO: JWT 토큰 파싱하여 사용자 ID 추출
        // 임시로 Bearer 제거 후 사용자 ID로 사용
        return authorization.replace("Bearer ", "");
    }
}