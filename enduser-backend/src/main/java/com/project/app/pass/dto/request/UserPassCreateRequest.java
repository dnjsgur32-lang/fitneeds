package com.project.app.pass.dto.request;

import lombok.Getter;

/**
 * 이용권 구매 요청 DTO
 *
 * ✔ 컨트롤러 입력 전용 객체
 * ✔ RequestParam 여러 개를 하나로 묶기 위함
 * ✔ 비즈니스 로직 절대 없음
 */
@Getter
public class UserPassCreateRequest {

    /**
     * 구매자 사용자 ID
     * USER 테이블의 user_id
     */
    private String userId;

    /**
     * 구매할 이용권 상품 ID
     * TICKET_PRODUCT.prod_id
     */
    private Long productId;

    /**
     * 초기 이용 횟수
     * (보통 상품에서 가져오지만, 지금은 명시적으로 받음)
     */
    private Integer initialCount;
}
