package com.project.app.pass_trade.service;

import com.project.app.pass_trade.entity.PassTradePost;
import com.project.app.pass_trade.entity.TradeStatus;
import com.project.app.pass_trade.repository.PassTradePostRepository;
import com.project.app.payment.service.PassTradePaymentCreator;
import com.project.app.userpass.service.UserPassService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Slf4j
@RequiredArgsConstructor
public class PassTradeCompleteService {

    private final PassTradePostRepository passTradePostRepository;
    private final UserPassService userPassService;
    private final PassTradePaymentCreator passTradePaymentCreator;

    @Transactional
    public void completeTrade(Long postId, String buyerId, int buyCount) {

        log.error("🔥 COMPLETE API CALLED postId={}, buyerId={}, buyCount={}", postId, buyerId, buyCount);
        PassTradePost post = passTradePostRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("거래 게시글이 존재하지 않습니다."));

        if (post.getSellCount() < buyCount) {
            throw new IllegalArgumentException("구매 수량 초과");
        }
        if (buyCount <= 0) {
            throw new IllegalArgumentException("구매 수량이 올바르지 않습니다.");
        }

        // 1️⃣ 판매자 차감
        userPassService.usePassForTrade(
                post.getUserPassId(),
                buyCount,
                "이용권 거래 판매 (게시글 ID: " + postId + ")"
        );


        // 2️⃣ 구매자 증가
        userPassService.addPassForTrade(
                buyerId,
                post.getSportType(),
                buyCount,
                "이용권 거래 구매 (게시글 ID: " + postId + ")"
        );

        // 3️⃣ 게시글 수량 감소
        post.setSellCount(post.getSellCount() - buyCount);

        if (post.getSellCount() == 0) {
            post.setTradeStatus(TradeStatus.SOLD);
        }

        // 4️⃣ 결제 생성
        BigDecimal unitPrice =
                post.getSaleAmount().divide(BigDecimal.valueOf(post.getSellCount()), 0, RoundingMode.DOWN);
        BigDecimal totalAmount =
                unitPrice.multiply(BigDecimal.valueOf(buyCount));

        passTradePaymentCreator.create(
                buyerId,
                totalAmount,
                postId,
                "이용권 거래 - " + post.getSportType().getSportNm()
        );

        passTradePostRepository.save(post);
    }
}
