package com.project.app.pass.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 결제 내역 엔티티
 * 이용권 거래 시 결제 정보 저장
 */
@Entity(name = "passpayment")
@Table(name = "payment")
@Data
@NoArgsConstructor
public class Payment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;
    
    // 결제자 ID
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    // 결제 금액 (Integer로 변경 - 원 단위)
    @Column(name = "amount", nullable = false)
    private Integer amount;
    
    // 결제 수단
    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;
    
    // 결제 상태
    @Column(name = "payment_status", nullable = false)
    private String paymentStatus;
    
    // 결제 설명
    @Column(name = "description")
    private String description;
    
    // PG사 거래 ID (실제 PG 연동 시 사용)
    @Column(name = "pg_transaction_id")
    private String pgTransactionId;
    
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
    
    // TODO: 실제 PG 연동 시 필요한 필드들
    // private String pgProvider; // PG사 (토스페이, 카카오페이 등)
    // private String approvalNumber; // 승인번호
    // private LocalDateTime approvedAt; // 승인 시간
}