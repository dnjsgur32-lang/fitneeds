package com.project.app.program.entity;

import com.project.app.global.entity.BaseTimeEntity;
import com.project.app.sportTypes.entity.SportType;
import com.project.app.userAdmin.entity.Branch;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;

@Entity
@Table(name = "PROGRAM")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 리플렉션용 생성자 보호
@EntityListeners(AuditingEntityListener.class)
public class Program extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prog_id")
    private Long progId;

    @Column(name = "prog_nm", nullable = false)
    private String progNm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sport_id", nullable = false)
    private SportType sport;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brch_id", nullable = false)
    private Branch branch;

    // Modern Java Tip: DB의 BIT(1)은 Hibernate 6에서 Boolean으로 자동 매핑됩니다.
    @Column(name = "use_yn")
    @ColumnDefault("1")
    private Boolean useYn;

    @Column(name = "one_time_amt", nullable = false)
    private BigDecimal oneTimeAmt;

    // DB 컬럼명이 대문자(RWD_GAME_PNT)여도 필드는 카멜케이스 사용
    @Column(name = "rwd_game_pt", nullable = false)
    private Integer rwdGamePnt;

    @Builder
    public Program(String progNm, SportType sport, Branch branch, BigDecimal oneTimeAmt, Integer rwdGamePnt) {
        this.progNm = progNm;
        this.sport = sport;
        this.branch = branch;
        this.oneTimeAmt = oneTimeAmt;
        this.rwdGamePnt = rwdGamePnt;
        this.useYn = true; // Default 설정
    }
}

