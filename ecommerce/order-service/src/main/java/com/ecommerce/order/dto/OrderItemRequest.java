package com.ecommerce.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 주문 상품 요청 DTO
 */
public record OrderItemRequest(

        @NotNull(message = "상품 ID는 필수입니다.") Long productId,

        @NotNull(message = "수량은 필수입니다.") @Min(value = 1, message = "수량은 최소 1개 이상이어야 합니다.") Integer quantity,

        String selectedOptions // 선택한 옵션 (JSON)
) {
}
