package com.project.app.product.entity;


import com.project.app.global.entity.BaseTimeEntity;
import com.project.app.userAdmin.entity.UserAdmin;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;

@Entity
@Table(name = "PASS_PRODUCT")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PassProduct extends BaseTimeEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prod_id")
    private Long prodId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sport_id", nullable = false)
    private SportType sport;

    @Column(name = "prod_nm", nullable = false, length = 100)
    private String prodNm;

    @Column(name = "prod_amt", nullable = false)
    private BigDecimal prodAmt;

    @Column(name = "prv_cnt", nullable = false)
    private Integer prvCnt;

    @Column(name = "use_yn", nullable = false)
    @ColumnDefault("1")
    private Boolean useYn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mod_usr_ID")
    private UserAdmin modUsrId;

    @Builder
    public PassProduct(SportType sport, String prodNm, BigDecimal prodAmt, Integer prvCnt) {
        this.sport = sport;
        this.prodNm = prodNm;
        this.prodAmt = prodAmt;
        this.prvCnt = prvCnt;
        this.useYn = true;
    }

    public void updateInfo(String prodNm, BigDecimal prodAmt, Integer prvCnt) {
        this.prodNm = prodNm;
        this.prodAmt = prodAmt;
        this.prvCnt = prvCnt;
    }

    public void updateStatus(Boolean useYn) {
        this.useYn = useYn;
    }
}

