package com.project.app.pass_trade.repository;

import com.project.app.pass_trade.domain.PassTradePost;
import com.project.app.pass_trade.domain.TradeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

// 거래 게시글 데이터 접근 계층
// PASS_TRADE_POST 테이블 CRUD 담당
// 동시성 제어를 위한 비관적 락 지원
@Repository
public interface PassTradePostRepository extends JpaRepository<PassTradePost, Long> {

    // 거래 상태별 게시글 목록 조회 (최신순)
    List<PassTradePost> findByTradeStatusOrderByRegDtDesc(TradeStatus tradeStatus);

    // 동시성 제어를 위한 비관적 락으로 게시글 조회
    // 거래 요청 및 완료 처리 시 동시 구매 방지용
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PassTradePost p WHERE p.postId = :postId")
    Optional<PassTradePost> findByIdWithLock(@Param("postId") Long postId);
}