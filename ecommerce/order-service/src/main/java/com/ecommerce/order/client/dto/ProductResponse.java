package com.ecommerce.order.client.dto;

import java.math.BigDecimal;

/**
 * Product Service에서 받아오는 상품 정보 DTO
 * 
 * product-service의 ProductResponse와 동일한 구조입니다.
 */
public record ProductResponse(
        Long id,
        String name,
        BigDecimal price,
        Integer stockQuantity,
        String status) {
}
