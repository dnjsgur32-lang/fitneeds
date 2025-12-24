package com.project.app.pass_trade.runner;

import com.project.app.pass.service.UserPassService;
import com.project.app.pass_trade.dto.request.PassTradePostCreateRequest;
import com.project.app.pass_trade.dto.request.PassTradeRequest;
import com.project.app.pass_trade.service.PassTradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

//@Component
@Order(2)
@RequiredArgsConstructor
public class PassTradeSmokeTestRunner implements CommandLineRunner {

    private final PassTradeService passTradeService;
    private final UserPassService userPassService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== [PASS TRADE] 이용권 거래 기능 테스트 시작 ===");

        try {
            String sellerId = "seller1";
            String buyerId = "buyer1";
            Long productId = 1L;

            // 판매자용 이용권 생성
            var sellerPass = userPassService.createUserPass(sellerId, productId, 10);
            System.out.println("판매자 이용권 생성: " + sellerPass.getUserPassId());

            // 판매글 등록
            PassTradePostCreateRequest createRequest = new PassTradePostCreateRequest();
            createRequest.setUserPassId(sellerPass.getUserPassId());
            createRequest.setSellCount(5);
            createRequest.setPricePerUnit(1000);
            createRequest.setTitle("이용권 판매합니다");
            createRequest.setContent("5회 이용권 판매");

            var post = passTradeService.createTradePost(sellerId, createRequest);
            System.out.println("판매글 등록 완료: postId=" + post.getPostId());

            // 거래 요청
            PassTradeRequest tradeRequest = new PassTradeRequest();
            tradeRequest.setTradeCount(3);

            var transaction = passTradeService.requestTrade(post.getPostId(), buyerId, tradeRequest);
            System.out.println("거래 요청 완료: transactionId=" + transaction.getTransactionId());

            // 거래 완료
            var completedTransaction = passTradeService.completeTrade(post.getPostId(), buyerId);
            System.out.println("거래 완료: status=" + completedTransaction.getTransactionStatus());

            System.out.println("=== [PASS TRADE] 테스트 성공 ===");

        } catch (Exception e) {
            System.err.println("=== [PASS TRADE] 테스트 실패: " + e.getMessage() + " ===");
        }
    }
}