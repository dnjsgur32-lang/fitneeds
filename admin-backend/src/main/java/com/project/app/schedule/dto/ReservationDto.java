package com.project.app.schedule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationDto {

    private Long rsvId;
    private String userId;
    private Long scheduleId;
    private Long branchId;
    private Long passId;
    private String sttsCd;
    private LocalDateTime rsvDt;
    private LocalDateTime rsvTime;
    private LocalDateTime regDt;
    private LocalDateTime updDt;
    private String cnclRsn;
    private String updId;
}

