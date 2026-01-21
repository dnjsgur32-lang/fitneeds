package com.project.app.pass_trade_transaction.repository;

import com.project.app.pass_trade.entity.PassTradePost;
import com.project.app.pass_trade.entity.PassTradeTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PassTradeTransactionRepository
        extends JpaRepository<PassTradeTransaction, Long> {

    // 🔥 판매 내역 조회 (내가 판매자인 거래)
    @Query("""
        select t
        from PassTradeTransaction t
        join PassTradePost p on t.postId = p.postId
        where p.sellerId = :sellerId
        order by t.regDt desc
    """)
    List<PassTradeTransaction> findSellTransactions(
            @Param("sellerId") String sellerId
    );
}
