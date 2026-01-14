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
    private final String endTm;        // 추가
    private final String branchName;   // 추가
    private final String programName;  // 추가
    private final int currentCount;    // 추가
    private final int maxCount;        // 추가
    private final String sttsCd;

    public static AttendanceScheduleDto of(
            Long schdId,
            String userId,
            String strtDt,
            String strtTm,
            String endTm,
            String branchName,
            String programName,
            int currentCount,
            int maxCount,
            String sttsCd
    ) {
        return new AttendanceScheduleDto(
            schdId, userId, strtDt, strtTm, endTm,
            branchName, programName, currentCount, maxCount, sttsCd
        );
    }
}


