package com.project.app.order.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.app.order.dto.PaymentRequestDto;
import com.project.app.order.dto.PurchaseResponseDto;
import com.project.app.order.service.PurchaseService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping("/orders/purchase")
    public ResponseEntity<?> purchase(@RequestBody PaymentRequestDto req) {
        try {
            // 간단한 요청 검증
            if (req == null) {
                Map<String, String> err = new HashMap<>();
                err.put("error", "요청 바디가 필요합니다.");
                return ResponseEntity.badRequest().body(err);
            }
            if (req.getUserId() == null || req.getUserId().isBlank()) {
                Map<String, String> err = new HashMap<>();
                err.put("error", "userId는 필수입니다.");
                return ResponseEntity.badRequest().body(err);
            }
            if (req.getProdId() == null) {
                Map<String, String> err = new HashMap<>();
                err.put("error", "prodId는 필수입니다.");
                return ResponseEntity.badRequest().body(err);
            }

            PurchaseResponseDto resp = purchaseService.purchase(req);
            return ResponseEntity.ok(resp);
        } catch (IllegalArgumentException e) {
            Map<String, String> err = new HashMap<>();
            err.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        } catch (Exception e) {
            Map<String, String> err = new HashMap<>();
            err.put("error", "서버 오류가 발생했습니다.");
            return ResponseEntity.status(500).body(err);
        }
    }
}
