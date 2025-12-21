package com.project.app.pass.domain;

import lombok.Data;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
@Data
public class Payment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "user_pass_id")
    private Long userPassId;
    
    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;
    
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    @Column(name = "status", nullable = false)
    private String status;
    
    @Column(name = "transaction_id")
    private String transactionId;
    
    @Column(name = "reg_dt")
    private LocalDateTime regDt;
    
    @Column(name = "upd_dt")
    private LocalDateTime updDt;
}