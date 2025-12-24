package com.project.app.pass_trade_transaction.service;

import com.project.app.pass_trade_transaction.dto.PassTradeTransactionResponse;
import com.project.app.pass_trade_transaction.repository.PassTradeTransactionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PassTradeTransactionService {

    private final PassTradeTransactionQueryRepository queryRepository;

    public List<PassTradeTransactionResponse> getAllTransactions(String userId) {
        return queryRepository.findAllByUserId(userId);
    }

    public Optional<PassTradeTransactionResponse> getTransaction(Long transactionId) {
        return queryRepository.findByTransactionId(transactionId);
    }

    public List<PassTradeTransactionResponse> getSellTransactions(String userId) {
        return queryRepository.findSellTransactionsByUserId(userId);
    }

    public List<PassTradeTransactionResponse> getBuyTransactions(String userId) {
        return queryRepository.findBuyTransactionsByUserId(userId);
    }
}