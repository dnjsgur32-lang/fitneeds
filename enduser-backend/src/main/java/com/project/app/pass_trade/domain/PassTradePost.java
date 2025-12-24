package com.project.app.pass_trade.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "pass_trade_post")
@Data
@NoArgsConstructor
public class PassTradePost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "post_id")
    private Long postId;

    @Column(name = "seller_id", nullable = false)
    private String sellerId;

    @Column(name = "user_pass_id", nullable = false)
    private Long userPassId;

    @Column(name = "sell_count", nullable = false)
    private Integer sellCount;

    @Column(name = "price_per_unit", nullable = false)
    private Integer pricePerUnit;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "content")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "trade_status", nullable = false)
    private TradeStatus tradeStatus = TradeStatus.ACTIVE;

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