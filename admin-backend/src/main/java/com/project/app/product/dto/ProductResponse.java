package com.project.app.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long prodId,
        Long sportId,
        String sportName,
        String prodNm,
        BigDecimal prodAmt,
        Integer prvCnt,
        Boolean useYn,
        LocalDateTime regDt,
        LocalDateTime updDt
) {
}
