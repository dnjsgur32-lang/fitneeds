package com.project.app.pass_trade.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.app.pass_trade.entity.PassTradePost;
import com.project.app.pass_trade.entity.TradeStatus;
import com.project.app.pass_trade.repository.PassTradePostRepository;
import com.project.app.payment.service.PaymentService;
import com.project.app.userpass.service.UserPassService;

import lombok.RequiredArgsConstructor;

/**
 * ===============================
 * 이용권 거래 완료 조립 서비스
 * ===============================
 * - 기존 서비스 로직 조합 전용
 * - 비즈니스 로직 직접 구현 ❌
 */
@Service
@RequiredArgsConstructor
public class PassTradeCompleteService {

    private final PassTradePostRepository passTradePostRepository;
    private final UserPassService userPassService;
    private final PaymentService paymentService;

    /**
     * 이용권 거래 완료
     */
    @Transactional
    public void completeTrade(
            Long postId,
            String buyerId,
            int buyCount
    ) {

        // 1️⃣ 거래 게시글 조회
        PassTradePost post = passTradePostRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("거래 게시글이 존재하지 않습니다."));

        // 2️⃣ 수량 검증
        if (post.getSellCount() < buyCount) {
            throw new IllegalArgumentException("구매 수량이 판매 수량을 초과했습니다.");
        }

        // 3️⃣ 판매자 이용권 차감
        userPassService.usePassForR(
                post.getUserPassId(),
                "이용권 거래 판매 (게시글 ID: " + postId + ")"
        );

        // 4️⃣ 구매자 이용권 증가
        userPassService.addPassForTrade(
                buyerId,
                post.getSportType(),
                buyCount,
                "이용권 거래 구매 (게시글 ID: " + postId + ")"
        );

        // 5️⃣ 거래 게시글 수량 감소
        post.setSellCount(post.getSellCount() - buyCount);

        // 6️⃣ 상태 변경
        if (post.getSellCount() == 0) {
            post.setTradeStatus(TradeStatus.SOLD);
        }

        // 7️⃣ 결제 생성 (PASS_TRADE)
        BigDecimal unitPrice =
                post.getSaleAmount().divide(BigDecimal.valueOf(buyCount));
        BigDecimal totalAmount =
                unitPrice.multiply(BigDecimal.valueOf(buyCount));

        paymentService.createPassTradePayment(
                buyerId,
                totalAmount,
                postId
        );

        passTradePostRepository.save(post);
    }
}
