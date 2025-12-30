package com.project.app.payment.controller;

import com.project.app.payment.dto.PaymentRequest;
import com.project.app.payment.dto.PaymentResponse;
import com.project.app.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/*
“현재 프로젝트에서는 PG 연동 없이
이용권 거래 시 결제를 즉시 완료 처리하도록 설계했습니다.
결제는 거래 API 내부에서 처리되며,
Payment 패키지는 추후 PG 연동을 고려한 확장 구조
*/


// 결제 처리 컨트롤러
// PG사 연동 및 결제 상태 관리 API 제공
// pass_trade에서 거래 완료 시 호출되는 독립 패키지
@Tag(name = "Payment", description = "결제 처리 API (현재는 즉시 결제 완료 방식)")
@RestController
@RequestMapping("/api/pass-payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // 결제 준비
    @Operation(summary = "결제 준비", description = "PG사 연동을 통해 결제를 준비합니다.")
    @PostMapping("/prepare")
        public ResponseEntity<PaymentResponse> prepare(@RequestBody PaymentRequest request) {

        Long targetId = 1L;                 // 예: 거래ID or 상품ID
        String targetName = "헬스 10회권";   // 예: 화면에 보여줄 이름

        PaymentResponse response =
                paymentService.prepare(request, targetId, targetName);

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