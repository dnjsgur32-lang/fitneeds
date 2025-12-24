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

@Service
@RequiredArgsConstructor
public class PassTradeService {

    private final PassTradePostRepository passTradePostRepository;
    private final PassTradeTransactionRepository passTradeTransactionRepository;
    private final UserPassRepository userPassRepository;
    private final UserPassService userPassService;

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
        post.setSaleAmount(request.getPricePerUnit());
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setStatusCode("SELLING");

        return convertToPostResponse(passTradePostRepository.save(post));
    }

    // 활성 거래 게시글 목록 조회
    @Transactional(readOnly = true)
    public List<PassTradePostResponse> getActiveTradePosts() {
        return passTradePostRepository
                .findByStatusCodeOrderByRegDtDesc("SELLING")
                .stream()
                .map(this::convertToPostResponse)
                .collect(Collectors.toList());
    }

    // 거래 요청
    @Transactional
    public PassTradeTransactionResponse requestTrade(Long postId, String buyerId, PassTradeRequest request) {

        PassTradePost post = passTradePostRepository
                .findByIdWithLock(postId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 거래 게시글입니다."));

        if (!"SELLING".equals(post.getStatusCode())) {
            throw new RuntimeException("거래할 수 없는 상태입니다.");
        }

        if (post.getSellerId().equals(buyerId)) {
            throw new RuntimeException("본인의 게시글은 구매할 수 없습니다.");
        }

        if (request.getTradeCount() > post.getSellCount()) {
            throw new RuntimeException("요청 수량이 판매 수량을 초과합니다.");
        }

        passTradeTransactionRepository
                .findByPostIdAndTransactionStatusIn(
                        postId,
                        Arrays.asList(TransactionStatus.REQUESTED, TransactionStatus.PAID)
                )
                .ifPresent(tx -> {
                    throw new RuntimeException("이미 진행 중인 거래가 있습니다.");
                });

        post.setStatusCode("RESERVED");
        passTradePostRepository.save(post);

        PassTradeTransaction transaction = new PassTradeTransaction();
        transaction.setPostId(postId);
        transaction.setBuyerId(buyerId);
        transaction.setSellerId(post.getSellerId());
        transaction.setTradeCount(request.getTradeCount());
        transaction.setTotalAmount(request.getTradeCount() * post.getSaleAmount());
        transaction.setTransactionStatus(TransactionStatus.REQUESTED);

        return convertToTransactionResponse(
                passTradeTransactionRepository.save(transaction)
        );
    }

    // 거래 완료
    @Transactional
    public PassTradeTransactionResponse completeTrade(Long postId, String buyerId) {

        PassTradeTransaction transaction = passTradeTransactionRepository
                .findByPostIdAndTransactionStatusIn(
                        postId,
                        Arrays.asList(TransactionStatus.REQUESTED, TransactionStatus.PAID)
                )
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

        Payment payment = createPayment(transaction);
        transaction.setPaymentId(payment.getPaymentId());
        transaction.setTransactionStatus(TransactionStatus.PAID);

        sellerPass.setRemainingCount(
                sellerPass.getRemainingCount() - transaction.getTradeCount()
        );
        if (sellerPass.getRemainingCount() == 0) {
            sellerPass.setStatus(PassStatus.USED_UP);
        }
        userPassRepository.save(sellerPass);

        UserPass buyerPass = userPassService.createUserPass(
                buyerId,
                sellerPass.getProductId(),
                transaction.getTradeCount()
        );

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
        post.setStatusCode("SOLD");

        passTradePostRepository.save(post);
        return convertToTransactionResponse(
                passTradeTransactionRepository.save(transaction)
        );
    }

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

    private PassTradePostResponse convertToPostResponse(PassTradePost post) {
        PassTradePostResponse response = new PassTradePostResponse();
        response.setPostId(post.getPostId());
        response.setSellerId(post.getSellerId());
        response.setUserPassId(post.getUserPassId());
        response.setSellCount(post.getSellCount());
        response.setPricePerUnit(post.getSaleAmount());
        response.setTitle(post.getTitle());
        response.setContent(post.getContent());
        response.setTradeStatus(TradeStatus.valueOf(post.getStatusCode()));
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
