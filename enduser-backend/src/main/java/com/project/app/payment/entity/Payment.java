package com.project.app.payment.entity;

import com.project.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PAYMENT")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Payment { // upd_dt 없음, BaseTimeEntity 상속 X 혹은 별도 처리

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pay_id")
    private Long payId;

    @Column(name = "ord_no", nullable = false, unique = true, length = 100)
    private String ordNo;

    // User와 연관관계 매핑 (Service에서 payment.getUser() 호출 시 필요)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usr_id", nullable = false)
    private User user;

    @Column(name = "pay_type_cd", nullable = false, length = 20)
    private String payTypeCode; // 결제유형

    @Column(name = "ref_id")
    private Long refId; // [2] Service에서 getRefId()로 호출하는 필드

    @Column(name = "pay_amt", nullable = false)
    private BigDecimal payAmt;

    @Column(name = "pay_method", nullable = false, length = 20)
    private String payMethod;

    @Column(name = "stts_cd", nullable = false, length = 20)
    private String sttsCd; // [3] Service에서 getSttsCd()로 호출하는 필드

    @CreatedDate
    @Column(name = "reg_dt")
    private LocalDateTime regDt;

    @Column(name = "pg_order_no", length = 100)
    private String pgOrderNo;

    // --- [4] 비즈니스 편의 메서드 (Service에서 updateStatus 호출 시 필요) ---
    public void updateStatus(String status) {
        this.sttsCd = status;
    }
}