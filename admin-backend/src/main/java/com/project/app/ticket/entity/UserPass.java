package com.project.app.ticket.entity;

import com.project.app.global.entity.BaseTimeEntity;
import com.project.app.product.entity.SportType;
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
    private Integer RemainingCount;

    @Column(name = "lst_prod_id")
    private Long lastProdId;

    @Column(name = "init_cnt")
    private Integer initCount;


    public void deductCount(int amount) {
        if (this.RemainingCount < amount) {
            throw new IllegalArgumentException("잔여 횟수가 부족합니다.");
        }
        this.RemainingCount -= amount;
    }

    public void updateInfo(Integer rmnCnt) {
        if (rmnCnt != null && rmnCnt >= 0) {
            this.RemainingCount = rmnCnt;
        }
    }

    public void updateStatus(String status) {
        this.passStatusCode = status;
    }

}

