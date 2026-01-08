package com.project.app.userpass.dto;

import java.time.LocalDateTime;

import com.project.app.userpass.entity.UserPass;

import lombok.Builder;

@Builder
public record MyPassSummaryDto(
    Long userPassId,
    String sportNm,
    Integer rmnCnt,
    String passStatusCd,
    LocalDateTime updDt
) {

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

