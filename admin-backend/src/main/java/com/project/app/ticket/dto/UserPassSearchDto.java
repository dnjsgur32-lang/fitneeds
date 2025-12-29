package com.project.app.ticket.dto;

import com.project.app.global.dto.BasePagingRequest;

public record UserPassSearchDto(
        String userId,      // 특정 회원 조회용 (추가)
        String username,
        String sportName,
        String status,
        BasePagingRequest paging
) {
    public UserPassSearchDto(String username, String sportName, String status) {
        this(null, username, sportName, status, null); // 마지막에 null 추가
    }

    // 서비스에서 사용 중인 4개 인자 생성자 추가 (userId 포함 버전)
    public UserPassSearchDto(String userId, String username, String sportName, String status) {
        this(userId, username, sportName, status, null); // 마지막에 null 추가
    }
}

