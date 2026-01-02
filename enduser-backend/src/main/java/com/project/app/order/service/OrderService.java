package com.project.app.order.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.app.order.dto.PaymentRequestDto;
import com.project.app.order.dto.PaymentResponseDto;
import com.project.app.payment.entity.Payment;
import com.project.app.payment.repository.PaymentRepository;
import com.project.app.product.repository.PassProductRepository;
import com.project.app.user.entity.User;
import com.project.app.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final PassProductRepository passProductRepository;

    @Transactional
    public PaymentResponseDto createOrder(PaymentRequestDto req) {
        User user = userRepository.findByUserId(req.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        var prod = passProductRepository.findById(req.getProdId())
                .orElseThrow(() -> new IllegalArgumentException("상품을 찾을 수 없습니다."));

        String ordNo = "ORD-" + UUID.randomUUID();

        // payTypeCode: 결제 유형(예: PASS_PAYMENT, SINGLE_PAYMENT, PASS_TRADE)
        // refId: 결제 대상 참조 ID (예: prodId가 이용권결제시 참조)
        // payMethod: 결제 수단(예: CARD, BANK_TRANSFER, VIRTUAL_ACCOUNT)
        // sttsCd: 결제 상태(REQUESTED, COMPLETED, CANCELLED)
        Payment p = Payment.builder()
                .ordNo(ordNo)
                .user(user)
                .payTypeCode(req.getPayTypeCode())
                .refId(req.getProdId())
                .payAmt(prod.getProdAmt())
                .payMethod(req.getPayMethod())
                .sttsCd("REQUESTED")
                .pgOrderNo(null)
                .build();

        p = paymentRepository.save(p);

        return PaymentResponseDto.builder()
                .payId(p.getPayId())
                .ordNo(p.getOrdNo())
                .sttsCd(p.getSttsCd())
                .payAmt(p.getPayAmt())
                .build();
    }
}
