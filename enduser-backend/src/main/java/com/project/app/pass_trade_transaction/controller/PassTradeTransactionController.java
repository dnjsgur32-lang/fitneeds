package com.project.app.pass_trade_transaction.controller;

import com.project.app.pass_trade_transaction.dto.PassTradeTransactionResponse;
import com.project.app.pass_trade_transaction.service.PassTradeTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pass-trade-transaction")
@RequiredArgsConstructor
public class PassTradeTransactionController {

    private final PassTradeTransactionService transactionService;

    @GetMapping
    public ResponseEntity<List<PassTradeTransactionResponse>> getAllTransactions(
            @RequestHeader("X-User-Id") String userId) {
        List<PassTradeTransactionResponse> transactions = transactionService.getAllTransactions(userId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<PassTradeTransactionResponse> getTransaction(
            @PathVariable Long transactionId) {
        return transactionService.getTransaction(transactionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/sell")
    public ResponseEntity<List<PassTradeTransactionResponse>> getSellTransactions(
            @RequestHeader("X-User-Id") String userId) {
        List<PassTradeTransactionResponse> transactions = transactionService.getSellTransactions(userId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/buy")
    public ResponseEntity<List<PassTradeTransactionResponse>> getBuyTransactions(
            @RequestHeader("X-User-Id") String userId) {
        List<PassTradeTransactionResponse> transactions = transactionService.getBuyTransactions(userId);
        return ResponseEntity.ok(transactions);
    }
}