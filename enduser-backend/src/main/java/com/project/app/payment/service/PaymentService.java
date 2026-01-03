package com.project.app.payment.service;

import com.project.app.payment.dto.PaymentRequest;
import com.project.app.payment.dto.PaymentResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 결제 처리 전용 서비스
// PG사 연동 및 결제 상태 관리 담당
// pass_trade에서 거래 완료 시 호출됨
// ⚠️ pass_trade 즉시구매 흐름에서는 사용하지 않음
// 외부 결제 연동 시 사용 예정
@Service
@Transactional
public class PaymentService {

    // 결제 준비
    // PG사 결제 준비 API 호출 및 결제 ID 발급
    public PaymentResponse prepare(PaymentRequest request,
                                   Long targetId,
                                   String targetName) {


        // TODO: PG사 결제 준비 API 호출
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(System.currentTimeMillis());
        response.setUserId(request.getUserId());
        response.setAmount(request.getAmount());
        response.setPaymentMethod(request.getPaymentMethod());
        response.setPaymentStatus("PREPARED");
        response.setDescription(request.getDescription());
        response.setPgTransactionId("PG_" + System.currentTimeMillis());

        response.setTargetName(targetName);
        response.setTargetId(targetId);
        return response;
    }

    // 결제 완료
    // PG사 결제 완료 처리 및 DB 저장
    public PaymentResponse complete(Long paymentId) {
        // TODO: PG사 결제 완료 처리 및 DB 저장
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(paymentId);
        response.setPaymentStatus("COMPLETED");
        return response;
    }
}