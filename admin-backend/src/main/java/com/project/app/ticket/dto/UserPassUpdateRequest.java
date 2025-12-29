package com.project.app.ticket.dto;

import jakarta.validation.constraints.NotNull;

public record UserPassUpdateRequest(
        @NotNull Integer rmnCnt, // 변경 후 최종 횟수 (또는 차감/증감분, 정책에 따라 다름)
        String memo              // 변경 사유 (ex: "전산 오류로 인한 2회 보상 지급")
) {
}

