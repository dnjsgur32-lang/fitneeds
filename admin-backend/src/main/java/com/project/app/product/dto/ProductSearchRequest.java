package com.project.app.product.dto;

public record ProductSearchRequest(
        Long sportId,
        Boolean useYn,
        String keyword
) {
}
