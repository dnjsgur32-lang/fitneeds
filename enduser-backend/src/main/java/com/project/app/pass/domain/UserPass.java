package com.project.app.pass.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

// 사용자 보유 이용권 엔티티
// 이용권 구매/사용/상태 관리의 핵심 도메인 객체
// pass_trade에서 거래 대상으로 참조됨
@Entity
@Table(name = "user_pass")
@Data
public class UserPass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_pass_id")
    private Long userPassId;

    // 이용권 소유자 ID
    @Column(name = "usr_id", nullable = false)
    private String userId;

    // 이용권 상품 ID
    @Column(name = "prod_id", nullable = false)
    private Long productId;

    // 최초 구매 수량
    @Column(name = "init_cnt", nullable = false)
    private Integer initialCount;

    // 현재 잔여 수량 (사용/판매 시 차감)
    @Column(name = "rmn_cnt", nullable = false)
    private Integer remainingCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "pass_status_cd", nullable = false)
    private PassStatus status;

    @Column(name = "reg_dt", updatable = false)
    private LocalDateTime regDt;

    @Column(name = "upd_dt")
    private LocalDateTime updDt;

    @PrePersist
    protected void onCreate() {
        this.regDt = LocalDateTime.now();
        this.updDt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updDt = LocalDateTime.now();
    }
}
