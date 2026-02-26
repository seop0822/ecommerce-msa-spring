package com.ecommerce.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderPartialCancelRequest(
        @NotNull(message = "사용자 id는 필수 입니다.") Long userId,
        @NotNull(message = "주문 Id는 필수 입니다.") Long orderId,
        @NotNull(message = "취소할 주문 상품 Id는 필수 입니다.") Long orderItemId,
        @NotNull(message = "취소 수량은 필수입니다.") @Positive(message = "취소 수량은 1이상이어야 합니다.") Integer cancelQuantity,
        String reason) {
}
