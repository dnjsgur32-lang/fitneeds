package com.project.app.attendance.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AttendanceScheduleDto {

    private final Long schdId;
    private final String userId;
    private final String strtDt;
    private final String strtTm;
    private final String sttsCd;

    public static AttendanceScheduleDto of(Long schdId, String userId, String strtDt, String strtTm, String sttsCd) {
        return new AttendanceScheduleDto(schdId, userId, strtDt, strtTm, sttsCd);
    }
}


