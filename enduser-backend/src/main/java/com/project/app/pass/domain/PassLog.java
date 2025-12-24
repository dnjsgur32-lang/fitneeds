package com.project.app.pass.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "pass_log")
@Data
public class PassLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pass_log_id")
    private Long passLogId;

    // USER_PASS.user_pass_id
    @Column(name = "user_pass_id", nullable = false)
    private Long userPassId;

    // USER.user_id
    @Column(name = "user_id", nullable = false)
    private String userId;

    // 로그 타입 (USE, BUY, TRADE_OUT, TRADE_IN 등)
    @Enumerated(EnumType.STRING)
    @Column(name = "log_type", nullable = false)
    private PassActionType actionType;

    // 증감 수량 (+ / -)
    @Column(name = "chg_cnt", nullable = false)
    private Integer countChange;

    // 사유 (선택)
    @Column(name = "chg_rsn")
    private String description;

    // 로그 발생 시각
    @Column(name = "reg_dt", updatable = false)
    private LocalDateTime regDt;

    // 관리자 처리자 (없으면 null)
    @Column(name = "pocs_usr_id")
    private String processUserId;

    @PrePersist
    protected void onCreate() {
        this.regDt = LocalDateTime.now();
    }
}
