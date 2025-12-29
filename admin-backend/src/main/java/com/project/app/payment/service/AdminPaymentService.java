package com.project.app.payment.service;

import com.project.app.config.security.SecurityHelper;
import com.project.app.payment.dto.PaymentListResponse;
import com.project.app.payment.dto.PaymentSearchDto;
import com.project.app.payment.entity.Payment;
import com.project.app.payment.mapper.PaymentMapper;
import com.project.app.payment.repository.PaymentRepository;
import com.project.app.product.entity.PassProduct;
import com.project.app.product.repository.PassProductRepository;
import com.project.app.ticket.entity.PassLog;
import com.project.app.ticket.entity.UserPass;
import com.project.app.ticket.repository.PassLogRepository;
import com.project.app.ticket.repository.UserPassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminPaymentService {

    private final PaymentMapper paymentMapper;
    private final PaymentRepository paymentRepository;
    private final PassProductRepository passProductRepository;
    private final UserPassRepository userPassRepository;
    private final PassLogRepository passLogRepository;
    private final SecurityHelper securityHelper;

    public List<PaymentListResponse> getPaymentList(PaymentSearchDto condition) {
        return paymentMapper.selectPaymentList(condition);
    }

    @Transactional
    public void approvePayment(String orderId) {
        Payment payment = paymentRepository.findByOrdNo(orderId)
                .orElseThrow(() -> new IllegalArgumentException("결제 정보를 찾을 수 없습니다."));

        if (!"PENDING".equals(payment.getSttsCd())) {
            throw new IllegalStateException("대기 상태의 주문만 승인/거절 가능합니다.");
        }

        payment.updateStatus("PAID");

        PassProduct product = passProductRepository.findById(payment.getRefId())
                .orElseThrow(() -> new IllegalArgumentException("상품 정보를 찾을 수 없습니다."));

        UserPass newUserPass = UserPass.builder()
                .user(payment.getUser())
                .sport(product.getSport())
                .passStatusCode("ACTIVE")
                .remainingCount(product.getPrvCnt())
                .initCount(product.getPrvCnt())
                .lastProdId(product.getProdId())
                .build();

        userPassRepository.save(newUserPass);

        PassLog passLog = PassLog.builder()
                .userPass(newUserPass)
                .chgTypeCd("PAYMENT_APPROVE")
                .chgCnt(product.getPrvCnt())
                .chgRsn("결제 승인 - 주문번호: " + orderId)
                .processedBy(securityHelper.getCurrentAdminOrNull())
                .build();

        passLogRepository.save(passLog);
    }

    @Transactional
    public void rejectPayment(String orderId) {
        Payment payment = paymentRepository.findByOrdNo(orderId)
                .orElseThrow(() -> new IllegalArgumentException("결제 정보를 찾을 수 없습니다."));

        if (!"PENDING".equals(payment.getSttsCd())) {
            throw new IllegalStateException("대기 상태의 주문만 승인/거절 가능합니다.");
        }

        payment.updateStatus("CANCELED");
    }
}
