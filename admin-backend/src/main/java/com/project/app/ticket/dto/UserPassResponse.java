package com.project.app.ticket.dto;

import java.time.LocalDateTime;

public record UserPassResponse(
        Long passId,
        String userName,      // 회원 이름 (Join)
        String sportName,     // 스포츠 종목 이름 (Join)
        String passStatusCode,   // 상태
        Integer remainingCount,       // 잔여 횟수
        LocalDateTime regDt   // 등록일
) {}
