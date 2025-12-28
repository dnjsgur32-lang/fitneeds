package com.project.app.product.entity;

import com.project.app.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "SPORT_TYPE")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class SportType extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sport_id")
    private Long sportId;

    @Column(name = "sport_nm", nullable = false, length = 100)
    private String sportNm; // 스포츠명 (헬스, 요가, 필라테스, 수영, ...)

    @Column(name = "sport_memo", length = 500)
    private String sportMemo; // 메모

    @Column(name = "use_yn", nullable = false)
    @ColumnDefault("1")
    private Boolean useYn; // 종목 사용 여부 (활성/비활성)

    @Column(name = "del_dt")
    private LocalDateTime delDt; // 삭제일시(비활성일시)

    // 비즈니스 메서드
    public void updateInfo(String sportNm, String sportMemo) {
        this.sportNm = sportNm;
        this.sportMemo = sportMemo;
    }

    public void activate() {
        this.useYn = true;
        this.delDt = null;
    }

    public void deactivate() {
        this.useYn = false;
        this.delDt = LocalDateTime.now();
    }
}

