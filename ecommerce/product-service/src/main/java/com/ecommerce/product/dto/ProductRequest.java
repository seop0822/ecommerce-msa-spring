package com.ecommerce.product.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 상품 등록/수정 요청 DTO
 * 
 * record = 불변 데이터 클래스
 * Validation 어노테이션으로 입력값 검증
 */
public record ProductRequest(

        @NotBlank(message = "상품명은 필수입니다") @Size(min = 2, max = 200, message = "상품명은 2~200자여야 합니다") String name,

        String description,

        @NotNull(message = "가격은 필수입니다") @DecimalMin(value = "0", message = "가격은 0 이상이어야 합니다") BigDecimal price,

        @NotNull(message = "재고는 필수입니다") @Min(value = 0, message = "재고는 0 이상이어야 합니다") Integer stock,

        Long categoryId,

        String imageUrl) {
}
