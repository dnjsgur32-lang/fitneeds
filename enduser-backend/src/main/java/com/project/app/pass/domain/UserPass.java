package com.project.app.pass.domain;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_pass")
@Data
public class UserPass {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_pass_id")
    private Long userPassId;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "pass_name", nullable = false)
    private String passName;
    
    @Column(name = "pass_type", nullable = false)
    private String passType;
    
    @Column(name = "total_count", nullable = false)
    private Integer totalCount;
    
    @Column(name = "remaining_count", nullable = false)
    private Integer remainingCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PassStatus status;
    
    @Column(name = "start_date")
    private LocalDateTime startDate;
    
    @Column(name = "end_date")
    private LocalDateTime endDate;
    
    @Column(name = "reg_dt")
    private LocalDateTime regDt;
    
    @Column(name = "upd_dt")
    private LocalDateTime updDt;

    @PrePersist
    public void onCreate() {
        this.regDt = LocalDateTime.now();
        this.updDt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.updDt = LocalDateTime.now();
    }
    }