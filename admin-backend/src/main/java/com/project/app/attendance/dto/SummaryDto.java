package com.project.app.attendance.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SummaryDto {

    private final int total;        // reserved
    private final int absent;       // canceled
    private final int attended;

    public static SummaryDto of(
            int total,       // reserved -> total
            int absent,      // canceled -> absent
            int attended
    ) {
        return new SummaryDto(total, absent, attended);
    }
}



