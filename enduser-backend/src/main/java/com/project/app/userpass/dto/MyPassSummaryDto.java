package com.project.app.userpass.dto;

import java.time.LocalDateTime;

import com.project.app.userpass.entity.UserPass;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MyPassSummaryDto {
    private Long userPassId;
    private String sportNm;
    private Integer rmnCnt;
    private String passStatusCd;
    private LocalDateTime updDt;

    public static MyPassSummaryDto of(UserPass p) {
        return MyPassSummaryDto.builder()
                .userPassId(p.getUserPassId())
                .sportNm(p.getSportType().getSportNm())
                .rmnCnt(p.getRmnCnt())
                .passStatusCd(p.getPassStatusCd().name())
                .updDt(p.getUpdDt())
                .build();
    }
}

