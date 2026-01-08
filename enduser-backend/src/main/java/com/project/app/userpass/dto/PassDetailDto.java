package com.project.app.userpass.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.project.app.userpass.entity.PassLog;
import com.project.app.userpass.entity.UserPass;

import lombok.Builder;

@Builder
public record PassDetailDto(
    Long userPassId,
    String sportNm,
    Integer rmnCnt,
    String passStatusCd,
    LocalDateTime regDt,
    LocalDateTime updDt,
    List<com.project.app.userpass.dto.PassLogDto> recentLogs
) {

    public static PassDetailDto of(UserPass p, List<PassLog> logs) {
        return PassDetailDto.builder()
                .userPassId(p.getUserPassId())
                .sportNm(p.getSportType().getSportNm())
                .rmnCnt(p.getRmnCnt())
                .passStatusCd(p.getPassStatusCd().name())
                .regDt(p.getRegDt())
                .updDt(p.getUpdDt())
                .recentLogs(logs.stream().map(com.project.app.userpass.dto.PassLogDto::of).collect(Collectors.toList()))
                .build();
    }
}
