package com.project.app.pass_trade.service;

import com.project.app.pass.domain.PassActionType;
import com.project.app.pass.domain.PassStatus;
import com.project.app.pass.domain.Payment;
import com.project.app.pass.domain.UserPass;
import com.project.app.pass.repository.PaymentRepository;
import com.project.app.pass.repository.UserPassRepository;
import com.project.app.pass.service.UserPassService;
import com.project.app.pass_trade.domain.PassTradePost;
import com.project.app.pass_trade.domain.PassTradeTransaction;
import com.project.app.pass_trade.domain.TradeStatus;
import com.project.app.pass_trade.domain.TransactionStatus;
import com.project.app.pass_trade.dto.request.PassTradePostCreateRequest;
import com.project.app.pass_trade.dto.request.PassTradeBuyRequest;
import com.project.app.pass_trade.dto.response.PassTradePostResponse;
import com.project.app.pass_trade.repository.PassTradePostRepository;
import com.project.app.pass_trade.repository.PassTradeTransactionRepository;
import com.project.app.pass_trade.dto.response.PassTradeTransactionResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

// 이용권 거래 핵심 비즈니스 서비스
// 거래 게시글 등록, 즉시 구매 처리 담당
// 총 금액 기준 설계, pricePerUnit 개념 제거
@Service
@RequiredArgsConstructor
public class PassTradeService {

    private final PassTradePostRepository passTradePostRepository;
    private final PassTradeTransactionRepository passTradeTransactionRepository;
    private final UserPassRepository userPassRepository;
    private final UserPassService userPassService;
    private final PaymentRepository paymentRepository;

    // 거래 게시글 등록
    @Transactional
    public PassTradePostResponse createTradePost(String sellerId, PassTradePostCreateRequest request) {
        
        UserPass userPass = userPassRepository
                .findByUserPassIdAndUserId(request.getUserPassId(), sellerId)
                .orElseThrow(() -> new RuntimeException("보유하지 않은 이용권입니다."));

        if (userPass.getStatus() != PassStatus.ACTIVE) {
            throw new RuntimeException("판매할 수 없는 이용권 상태입니다.");
        }

        if (userPass.getRemainingCount() < request.getSellCount()) {
            throw new RuntimeException("판매 수량이 보유 수량을 초과합니다.");
        }

        PassTradePost post = new PassTradePost();
        post.setSellerId(sellerId);
        post.setUserPassId(request.getUserPassId());
        post.setSellCount(request.getSellCount());
        post.setSaleAmount(request.getSaleAmount()); // 전체 판매 금액
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setTradeStatus(TradeStatus.SELLING);

        PassTradePost savedPost = passTradePostRepository.save(post);
        
        return convertToPostResponse(savedPost);
    }

    // 활성 거래 게시글 목록 조회
    @Transactional(readOnly = true)
    public List<PassTradePostResponse> getActiveTradePosts() {
        List<PassTradePost> posts = passTradePostRepository
                .findByTradeStatusOrderByRegDtDesc(TradeStatus.SELLING);
        
        return posts.stream()
                .map(this::convertToPostResponse)
                .collect(Collectors.toList());
    }

    // 즉시 구매 처리 (총 금액 기준 설계)
    @Transactional
    public PassTradeTransactionResponse buyTrade(Long postId, String buyerId, PassTradeBuyRequest request) {
        
        // 1) PassTradePost 비관적 락 조회
        PassTradePost post = passTradePostRepository
                .findByIdWithLock(postId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 거래 게시글입니다."));

        // 2) 게시글 상태 SELLING 검증
        if (post.getTradeStatus() != TradeStatus.SELLING) {
            throw new RuntimeException("판매 중이 아닌 게시글입니다.");
        }

        // 3) 판매자 ≠ 구매자 검증
        if (post.getSellerId().equals(buyerId)) {
            throw new RuntimeException("본인의 게시글은 구매할 수 없습니다.");
        }

        // 4) tradeCount 기준 판매자 USER_PASS 수량 검증
        UserPass sellerPass = userPassRepository
                .findByUserPassIdAndUserId(post.getUserPassId(), post.getSellerId())
                .orElseThrow(() -> new RuntimeException("판매자의 이용권을 찾을 수 없습니다."));

        Integer tradeCount = request.getTradeCount();
        if (sellerPass.getRemainingCount() < tradeCount) {
            throw new RuntimeException("판매자의 이용권 수량이 부족합니다.");
        }

        // 1️⃣ 구매 수량 기본 검증
        if (tradeCount == null || tradeCount <= 0) {
            throw new IllegalArgumentException("구매 수량은 1 이상이어야 합니다.");
        }

        if (tradeCount > post.getSellCount()) {
            throw new RuntimeException("구매 수량이 판매 수량을 초과합니다.");
        }

       // 3️⃣ 0 나눗셈 방어 (중요)
        if (post.getSellCount() == 0) {
            throw new IllegalStateException("판매 수량이 0인 게시글입니다.");
        }

        // 5) tradeAmount 계산: (saleAmount / sellCount) × tradeCount
        Integer tradeAmount = (post.getSaleAmount() / post.getSellCount()) * tradeCount;

        // 6) Payment 생성 및 DB 저장 (@GeneratedValue 사용)
        Payment payment = new Payment();
        payment.setUserId(buyerId);
        payment.setAmount(tradeAmount);
        payment.setPaymentMethod("CARD");
        payment.setPaymentStatus("SUCCESS");
        payment.setDescription("이용권 구매");
        
        Payment savedPayment = paymentRepository.save(payment);

        // 7) PassTradeTransaction 생성 (COMPLETED)
        PassTradeTransaction transaction = new PassTradeTransaction();
        transaction.setPostId(postId);
        transaction.setBuyerId(buyerId);
        transaction.setSellerId(post.getSellerId());
        transaction.setTradeCount(tradeCount);
        transaction.setTotalAmount(tradeAmount); // 실제 거래 총액
        transaction.setTransactionStatus(TransactionStatus.COMPLETED);
        transaction.setPaymentId(savedPayment.getPaymentId());

        PassTradeTransaction savedTransaction = passTradeTransactionRepository.save(transaction);

        // 8) 판매자 USER_PASS 차감 (tradeCount 기준)
        sellerPass.setRemainingCount(sellerPass.getRemainingCount() - tradeCount);
        if (sellerPass.getRemainingCount() == 0) {
            sellerPass.setStatus(PassStatus.USED_UP);
        }
        userPassRepository.save(sellerPass);

        // 9) 구매자 USER_PASS 증가 (없으면 신규 생성)
        UserPass buyerPass = userPassService.createUserPass(
                buyerId, 
                sellerPass.getProductId(), 
                tradeCount
        );

        // 10) PASS_LOG (SELL / BUY) 생성
        userPassService.createPassLog(
                sellerPass.getUserPassId(),
                post.getSellerId(),
                PassActionType.SELL,
                -tradeCount,
                "이용권 판매 (거래ID: " + savedTransaction.getTransactionId() + ")"
        );

        userPassService.createPassLog(
                buyerPass.getUserPassId(),
                buyerId,
                PassActionType.BUY,
                tradeCount,
                "이용권 구매 (거래ID: " + savedTransaction.getTransactionId() + ")"
        );

        // 11) 게시글 상태 SELLING → SOLD 변경
        post.setTradeStatus(TradeStatus.SOLD);
        passTradePostRepository.save(post);

        return convertToTransactionResponse(savedTransaction);
    }

    // DTO 변환 메서드
    private PassTradePostResponse convertToPostResponse(PassTradePost post) {
        PassTradePostResponse response = new PassTradePostResponse();
        response.setPostId(post.getPostId());
        response.setSellerId(post.getSellerId());
        response.setUserPassId(post.getUserPassId());
        response.setSellCount(post.getSellCount());
        response.setSaleAmount(post.getSaleAmount()); // saleAmount 사용
        response.setTitle(post.getTitle());
        response.setContent(post.getContent());
        response.setTradeStatus(post.getTradeStatus());
        response.setRegDt(post.getRegDt());
        response.setUpdDt(post.getUpdDt());
        return response;
    }

    private PassTradeTransactionResponse convertToTransactionResponse(PassTradeTransaction transaction) {
        PassTradeTransactionResponse response = new PassTradeTransactionResponse();
        response.setTransactionId(transaction.getTransactionId());
        response.setPostId(transaction.getPostId());
        response.setBuyerId(transaction.getBuyerId());
        response.setSellerId(transaction.getSellerId());
        response.setTradeCount(transaction.getTradeCount());
        response.setTotalAmount(transaction.getTotalAmount());
        response.setTransactionStatus(transaction.getTransactionStatus());
        response.setPaymentId(transaction.getPaymentId());
        response.setRegDt(transaction.getRegDt());
        response.setUpdDt(transaction.getUpdDt());
        return response;
    }
}