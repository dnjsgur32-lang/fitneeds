package com.project.app.pass.domain;

import jakarta.persistence.Enumerated;
import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pass_log")
@Data
public class PassLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pass_log_id")
    private Long passLogId;
    
    @Column(name = "user_pass_id", nullable = false)
    private Long userPassId;
    
    @Column(name = "user_id", nullable = false)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private PassActionType actionType;
    
    @Column(name = "count_change")
    private Integer countChange;
    
    @Column(name = "remaining_count_after")
    private Integer remainingCountAfter;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "reg_dt")
    private LocalDateTime regDt;
}