package com.project.app.ticket.entity;

import com.project.app.global.entity.BaseTimeEntity;
import com.project.app.sportTypes.entity.SportType;
import com.project.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
@Table(name = "USER_PASS", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_user_sport_type",
                columnNames = {"usr_id", "sport_id"} // 실제 DB 컬럼명 기준
        )
})
public class UserPass extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_pass_id")
    private Long passId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usr_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sport_id", nullable = false)
    private SportType sport;

    @Column(name = "pass_status_cd", nullable = false, length = 20)
    private String passStatusCode;

    @Column(name = "rmn_cnt", nullable = false)
    private Integer remainingCount;

    @Column(name = "lst_prod_id")
    private Long lastProdId;

    @Column(name = "init_cnt", nullable = false)
    private Integer initCount;


    public void deductCount(int amount) {
        // 1. 상태 검증 로직 추가 (정지 상태라면 예외 발생)
        if (!"ACTIVE".equals(this.passStatusCode)) {
            throw new IllegalStateException("현재 이용권이 활성(ACTIVE) 상태가 아닙니다. (현재 상태: " + this.passStatusCode + ")");
        }

        // 2. 기존 잔여 횟수 체크
        if (this.remainingCount < amount) {
            throw new IllegalArgumentException("잔여 횟수가 부족합니다.");
        }

        this.remainingCount -= amount;
    }

    /**
     * 예약 취소 시 횟수 복구
     */
    public void restore(int amount) {
        if (amount > 0) {
            this.remainingCount += amount;
        }
    }

    public void updateInfo(Integer rmnCnt) {
        if (rmnCnt != null && rmnCnt >= 0) {
            this.remainingCount = rmnCnt;
        }
    }

    public void updateStatus(String status) {
        this.passStatusCode = status;
    }

    /**
     * 기존 티켓에 횟수를 추가합니다 (Top-up)
     * initCnt와 remainingCount 모두 증가시킵니다.
     */
    public void topUp(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("추가 횟수는 0보다 커야 합니다.");
        }
        this.remainingCount += amount;
        this.initCount = (this.initCount != null ? this.initCount : 0) + amount;
    }

    /**
     * 최신 상품 ID를 업데이트합니다.
     */
    public void updateLastProduct(Long prodId) {
        this.lastProdId = prodId;
    }

    public int updateRemainingCount(Integer newCnt) {
        if (newCnt == null || newCnt < 0) {
            throw new IllegalArgumentException("올바르지 않은 횟수입니다.");
        }
        int diff = newCnt - this.remainingCount; // 변화량 계산
        this.remainingCount = newCnt;
        return diff; // 변화량 반환
    }

}

