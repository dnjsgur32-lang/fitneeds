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

    /**
     * 결제 유형 코드 (pay_type_cd)
     * - 목적: 결제의 '유형'을 나타냅니다.
     * - 예: "PASS_PAYMENT"(이용권결제), "SINGLE_PAYMENT"(단건결제), "PASS_TRADE"(이용권거래)
     * - 서비스 로직에서 payTypeCode는 어떤 참조(refId)를 사용하는지/어떤 비즈니스 플로우인지 구분할 때 사용합니다.
     */
    @Column(name = "pay_type_cd", nullable = false, length = 20)
    private String payTypeCode;

    /**
     * 참조 ID (ref_id)
     * - 목적: 결제 대상의 식별자(유연한 참조 필드)
     * - 의미 예시:
     *   - 단건결제(SINGLE_PAYMENT): 스케줄 ID (scheduleId)
     *   - 이용권결제(PASS_PAYMENT): 이용권상품 ID (passProductId)
     *   - 거래(PASS_TRADE): 거래 게시판의 글 ID (tradePostId)
     */
    @Column(name = "ref_id")
    private Long refId; // 참조ID(단건:스케줄, 이용권:상품, 거래:게시판 등)

    @Column(name = "pay_amt", nullable = false)
    private BigDecimal payAmt;

    /**
     * 결제 수단 (pay_method)
     * - 예: "CARD", "BANK_TRANSFER", "VIRTUAL_ACCOUNT"(무통장입금), "ACCOUNT_TRANSFER" 등
     * - payTypeCode(유형)과는 별개로 사용자가 결제에 사용한 수단을 나타냅니다.
     */
    @Column(name = "pay_method", nullable = false, length = 20)
    private String payMethod;

    /**
     * 결제 상태 코드 (stts_cd)
     * - 예: "REQUESTED"(결제 요청), "COMPLETED"(결제 완료), "CANCELLED"(결제 취소)
     * - 결제의 현재 상태를 나타내며, 결제 승인/취소 흐름을 관리하는 데 사용됩니다.
     */
    @Column(name = "stts_cd", nullable = false, length = 20)
    private String sttsCd;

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