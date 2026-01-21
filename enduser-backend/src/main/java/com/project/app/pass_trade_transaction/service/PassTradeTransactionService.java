package com.project.app.pass_trade_transaction.service;

import com.project.app.pass_trade.dto.response.PassTradeTransactionResponse;
import com.project.app.pass_trade.repository.PassTradeTransactionRepository;
import com.project.app.pass_trade_transaction.repository.PassTradeTransactionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// 거래 내역 조회 전용 서비스 (내부 사용)
// 외부 API로 노출되지 않음, 내부 조회(Read Model) 전용
// 관리자 화면, 통계, 분석용으로만 사용
@Service
@RequiredArgsConstructor
public class PassTradeTransactionService {

    private final PassTradeTransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public List<PassTradeTransactionResponse> getSellTransactions(String sellerId) {
        return transactionRepository.findSellTransactions(sellerId)
                .stream()
                .map(PassTradeTransactionResponse::from) // 없으면 기존 변환 메서드
                .toList();
    }

}