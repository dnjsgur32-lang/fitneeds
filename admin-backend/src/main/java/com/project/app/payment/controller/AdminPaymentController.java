package com.project.app.payment.controller;

import com.project.app.payment.dto.PaymentListResponse;
import com.project.app.payment.dto.PaymentSearchDto;
import com.project.app.payment.service.AdminPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "[관리자] 무통장 입금 결제 관리", description = "무통장입금 조회,승인,거절")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payment-requests")
public class AdminPaymentController {

    private final AdminPaymentService paymentService;

    // 1. 입금 대기 리스트 조회 (전체 조회 + 공통 포맷)
    // GET /api/payment-requests?status=PENDING
    // Header: Authorization: Bearer {token}
    @Operation(summary = "입금 대기 리스트 조회", description = "상태에 따른 전체 목록을 반환합니다. (페이지네이션 프론트 처리)")
    @GetMapping
    public ResponseEntity<List<PaymentListResponse>> getPaymentRequests(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authorization,
            @RequestParam(defaultValue = "PENDING") String status
    ) {
        if (!List.of("PENDING", "APPROVED", "REJECTED").contains(status)) {
            return ResponseEntity.badRequest().build();
        }

        PaymentSearchDto condition = new PaymentSearchDto(status);
        List<PaymentListResponse> list = paymentService.getPaymentList(condition);

        return ResponseEntity.ok(list);
    }

    // 2. 입금 확인(승인)
    @Operation(summary = "입금 확인 및 승인")
    @PatchMapping("/{orderId}/approve")
    public ResponseEntity<String> approvePayment(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authorization,
            @PathVariable String orderId
    ) {
        paymentService.approvePayment(orderId);
        return ResponseEntity.ok("입금 승인 및 이용권 발급이 완료되었습니다.");
    }

    // 3. 입금 거절 (취소)
    @Operation(summary = "입금 거절")
    @PatchMapping("/{orderId}/reject")
    public ResponseEntity<String> rejectPayment(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authorization,
            @PathVariable String orderId
    ) {
        paymentService.rejectPayment(orderId);
        return ResponseEntity.ok("입금 요청이 거절(취소)되었습니다.");
    }
}