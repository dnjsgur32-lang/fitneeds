package com.project.app.userpass.dto;

import java.time.LocalDateTime;

import com.project.app.userpass.entity.PassLog;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PassLogDto {
    private Long passLogId;
    private String chgTypeCd;
    private Integer chgCnt;
    private String chgRsn;
    private LocalDateTime regDt;

    public static PassLogDto of(PassLog l) {
        return PassLogDto.builder()
                .passLogId(l.getPassLogId())
                .chgTypeCd(l.getChgTypeCd())
                .chgCnt(l.getChgCnt())
                .chgRsn(l.getChgRsn())
                .regDt(l.getRegDt())
                .build();
    }
}

