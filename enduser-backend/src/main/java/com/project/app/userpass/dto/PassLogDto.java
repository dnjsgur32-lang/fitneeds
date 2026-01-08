package com.project.app.userpass.dto;

import java.time.LocalDateTime;

import com.project.app.userpass.entity.PassLog;

import lombok.Builder;

@Builder
public record PassLogDto(
    Long passLogId,
    String chgTypeCd,
    Integer chgCnt,
    String chgRsn,
    LocalDateTime regDt
) {

    public static PassLogDto of(PassLog l) {
        return PassLogDto.builder()
                .passLogId(l.getPassLogId())
                .chgTypeCd(l.getChgTypeCd().name())
                .chgCnt(l.getChgCnt())
                .chgRsn(l.getChgRsn())
                .regDt(l.getRegDt())
                .build();
    }
}

