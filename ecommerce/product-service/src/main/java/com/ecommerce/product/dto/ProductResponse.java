package com.ecommerce.product.dto;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 상품 응답 DTO
 * 
 * Entity를 직접 반환하지 않고 DTO로 변환
 * - 필요한 정보만 노출
 * - 순환 참조 방지
 */
public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        ProductStatus status,
        String imageUrl,
        Long categoryId,
        String categoryName,
        LocalDateTime createdAt) {
    /**
     * Entity → DTO 변환
     * 
     * 왜 팩토리 메서드?
     * - 변환 로직을 한 곳에서 관리
     * - new 대신 ProductResponse.from(product) 호출
     */
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getStatus(),
                product.getImageUrl(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getCreatedAt());
    }
}