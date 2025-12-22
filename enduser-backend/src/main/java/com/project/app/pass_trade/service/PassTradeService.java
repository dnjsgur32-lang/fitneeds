package com.project.app.pass_trade.service;

import com.project.app.pass.domain.PassActionType;
import com.project.app.pass.domain.PassStatus;
import com.project.app.pass.domain.Payment;
import com.project.app.pass.domain.UserPass;
import com.project.app.pass.repository.UserPassRepository;
import com.project.app.pass.service.UserPassService;
import com.project.app.pass_trade.domain.PassTradePost;
import com.project.app.pass_trade.domain.PassTradeTransaction;
import com.project.app.pass_trade.domain.TradeStatus;
import com.project.app.pass_trade.domain.TransactionStatus;
import com.project.app.pass_trade.dto.request.PassTradePostCreateRequest;
import com.project.app.pass_trade.dto.request.PassTradeRequest;
import com.project.app.pass_trade.dto.response.PassTradePostResponse;
import com.project.app.pass_trade.dto.response.PassTradeTransactionResponse;
import com.project.app.pass_trade.repository.PassTradePostRepository;
import com.project.app.pass_trade.repository.PassTradeTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

// 이용권 거래 핵심 비즈니스 서비스
// 거래 게시글 등록, 거래 요청, 거래 완료 처리 담당
// pass 도메인의 UserPassService에 의존하여 이용권 조작
@Service
@RequiredArgsConstructor
public class PassTradeService {

    private final PassTradePostRepository passTradePostRepository;
    private final PassTradeTransactionRepository passTradeTransactionRepository;
    private final UserPassRepository userPassRepository;
    private final UserPassService userPassService;

    // 거래 게시글 등록
    // 판매자의 이용권 보유 여부 및 수량 검증 후 게시글 생성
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
        post.setPricePerUnit(request.getPricePerUnit());
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setTradeStatus(TradeStatus.ACTIVE);

        PassTradePost savedPost = passTradePostRepository.save(post);
        
        return convertToPostResponse(savedPost);
    }

    // 활성 거래 게시글 목록 조회
    @Transactional(readOnly = true)
    public List<PassTradePostResponse> getActiveTradePosts() {
        List<PassTradePost> posts = passTradePostRepository
                .findByTradeStatusOrderByRegDtDesc(TradeStatus.ACTIVE);
        
        return posts.stream()
                .map(this::convertToPostResponse)
                .collect(Collectors.toList());
    }

    // 거래 요청 (구매 시도)
    // 게시글 상태를 RESERVED로 변경하고 거래 트랜잭션 생성
    @Transactional
    public PassTradeTransactionResponse requestTrade(Long postId, String buyerId, PassTradeRequest request) {
        
        // 동시성 제어: 비관적 락으로 게시글 조회
        PassTradePost post = passTradePostRepository
                .findByIdWithLock(postId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 거래 게시글입니다."));

        if (post.getTradeStatus() != TradeStatus.ACTIVE) {
            throw new RuntimeException("거래할 수 없는 상태입니다.");
        }

        if (post.getSellerId().equals(buyerId)) {
            throw new RuntimeException("본인의 게시글은 구매할 수 없습니다.");
        }

        if (request.getTradeCount() > post.getSellCount()) {
            throw new RuntimeException("요청 수량이 판매 수량을 초과합니다.");
        }

        List<TransactionStatus> activeStatuses = Arrays.asList(
                TransactionStatus.REQUESTED, TransactionStatus.PAID);
        
        passTradeTransactionRepository
                .findByPostIdAndTransactionStatusIn(postId, activeStatuses)
                .ifPresent(tx -> {
                    throw new RuntimeException("이미 진행 중인 거래가 있습니다.");
                });

        post.setTradeStatus(TradeStatus.RESERVED);
        passTradePostRepository.save(post);

        PassTradeTransaction transaction = new PassTradeTransaction();
        transaction.setPostId(postId);
        transaction.setBuyerId(buyerId);
        transaction.setSellerId(post.getSellerId());
        transaction.setTradeCount(request.getTradeCount());
        transaction.setTotalAmount(request.getTradeCount() * post.getPricePerUnit());
        transaction.setTransactionStatus(TransactionStatus.REQUESTED);

        PassTradeTransaction savedTransaction = passTradeTransactionRepository.save(transaction);
        
        return convertToTransactionResponse(savedTransaction);
    }

    // 거래 완료 처리 (결제 성공 가정)
    // 핵심 비즈니스 트랜잭션: 여러 테이블을 하나의 트랜잭션으로 처리
    @Transactional
    public PassTradeTransactionResponse completeTrade(Long postId, String buyerId) {
        
        PassTradeTransaction transaction = passTradeTransactionRepository
                .findByPostIdAndTransactionStatusIn(postId, 
                        Arrays.asList(TransactionStatus.REQUESTED, TransactionStatus.PAID))
                .orElseThrow(() -> new RuntimeException("진행 중인 거래가 없습니다."));

        if (!transaction.getBuyerId().equals(buyerId)) {
            throw new RuntimeException("거래 권한이 없습니다.");
        }

        PassTradePost post = passTradePostRepository
                .findByIdWithLock(postId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 거래 게시글입니다."));

        UserPass sellerPass = userPassRepository
                .findByUserPassIdAndUserId(post.getUserPassId(), post.getSellerId())
                .orElseThrow(() -> new RuntimeException("판매자의 이용권을 찾을 수 없습니다."));

        if (sellerPass.getRemainingCount() < transaction.getTradeCount()) {
            throw new RuntimeException("판매자의 이용권 수량이 부족합니다.");
        }

        // 결제 처리 (성공 가정)
        Payment payment = createPayment(transaction);
        transaction.setPaymentId(payment.getPaymentId());
        transaction.setTransactionStatus(TransactionStatus.PAID);

        // 판매자 이용권 차감
        sellerPass.setRemainingCount(sellerPass.getRemainingCount() - transaction.getTradeCount());
        if (sellerPass.getRemainingCount() == 0) {
            sellerPass.setStatus(PassStatus.USED_UP);
        }
        userPassRepository.save(sellerPass);

        // 구매자 이용권 생성
        UserPass buyerPass = userPassService.createUserPass(
                buyerId, 
                sellerPass.getProductId(), 
                transaction.getTradeCount()
        );

        // 로그 기록
        userPassService.createPassLog(
                sellerPass.getUserPassId(),
                post.getSellerId(),
                PassActionType.SELL,
                -transaction.getTradeCount(),
                "이용권 판매 (거래ID: " + transaction.getTransactionId() + ")"
        );

        userPassService.createPassLog(
                buyerPass.getUserPassId(),
                buyerId,
                PassActionType.BUY,
                transaction.getTradeCount(),
                "이용권 구매 (거래ID: " + transaction.getTransactionId() + ")"
        );

        transaction.setTransactionStatus(TransactionStatus.COMPLETED);
        PassTradeTransaction completedTransaction = passTradeTransactionRepository.save(transaction);

        post.setTradeStatus(TradeStatus.COMPLETED);
        passTradePostRepository.save(post);

        return convertToTransactionResponse(completedTransaction);
    }

    // 결제 처리 (성공 가정)
    private Payment createPayment(PassTradeTransaction transaction) {
        Payment payment = new Payment();
        payment.setUserId(transaction.getBuyerId());
        payment.setAmount(transaction.getTotalAmount());
        payment.setPaymentMethod("CARD");
        payment.setPaymentStatus("SUCCESS");
        payment.setDescription("이용권 구매 (거래ID: " + transaction.getTransactionId() + ")");
        payment.setPaymentId(System.currentTimeMillis());
        return payment;
    }

    // DTO 변환 메서드
    private PassTradePostResponse convertToPostResponse(PassTradePost post) {
        PassTradePostResponse response = new PassTradePostResponse();
        response.setPostId(post.getPostId());
        response.setSellerId(post.getSellerId());
        response.setUserPassId(post.getUserPassId());
        response.setSellCount(post.getSellCount());
        response.setPricePerUnit(post.getPricePerUnit());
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