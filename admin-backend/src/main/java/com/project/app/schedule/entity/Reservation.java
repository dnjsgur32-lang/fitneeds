package com.project.app.schedule.entity;

import com.project.app.user.entity.User;
import com.project.app.userAdmin.entity.Branch;
import com.project.app.ticket.entity.UserPass;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "RESERVATION")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rsv_id")
    private Long rsvId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usr_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schd_id", nullable = false)
    private Schedule schedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pass_id")
    private UserPass pass;

    @Column(name = "stts_cd", nullable = false, length = 20)
    private String sttsCd; // 예약 상태 (예약중, 완료, 취소 등)

    @CreatedDate
    @Column(name = "rsv_dt", nullable = false, updatable = false)
    private LocalDate rsvDt;

    @Column(name = "rsv_time", nullable = false)
    private LocalTime rsvTime;

    @CreatedDate
    @Column(name = "reg_dt", nullable = false, updatable = false)
    private LocalDateTime regDt;

    @LastModifiedDate
    @Column(name = "upd_dt")
    private LocalDateTime updDt;

    @Column(name = "cncl_rsn", length = 255)
    private String cnclRsn; // 취소 사유

    @Column(name = "upd_id", length = 50)
    private String updId; // 수정자

    /**
     * 예약 상태 업데이트
     */
    public void updateStatus(String status) {
        this.sttsCd = status;
    }

    /**
     * 예약 시간 업데이트
     */
    public void updateReservationTime(LocalDateTime reservationTime) {
        if (reservationTime != null) {
            this.rsvTime = reservationTime;
        }
    }

    /**
     * 예약 취소
     */
    public void cancel(String cancelReason, String updatedBy) {
        this.sttsCd = "CANCELED";
        this.cnclRsn = cancelReason;
        this.updId = updatedBy;
    }
}

