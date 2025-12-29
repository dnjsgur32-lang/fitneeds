package com.project.app.payment.controller;

import com.project.app.payment.dto.PaymentRequest;
import com.project.app.payment.dto.PaymentResponse;
import com.project.app.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 결제 처리 컨트롤러
// PG사 연동 및 결제 상태 관리 API 제공
// pass_trade에서 거래 완료 시 호출되는 독립 패키지
@RestController
@RequestMapping("/api/pass-payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // 결제 준비
    @Operation(summary = "결제 준비", description = "PG사 연동을 통해 결제를 준비합니다.")
    @PostMapping("/prepare")
    public ResponseEntity<PaymentResponse> prepare(@RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.prepare(request);
        return ResponseEntity.ok(response);
    }

    // 결제 완료
    @Operation(summary = "결제 완료", description = "준비된 결제를 완료 처리합니다.")
    @PostMapping("/complete")
    public ResponseEntity<PaymentResponse> complete(@RequestParam Long paymentId) {
        PaymentResponse response = paymentService.complete(paymentId);
        return ResponseEntity.ok(response);
    }
}