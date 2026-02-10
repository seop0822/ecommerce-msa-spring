package com.ecommerce.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 주문 생성 요청 DTO
 */
public record CreateOrderRequest(

        @NotEmpty(message = "주문 상품은 필수입니다.") List<@Valid OrderItemRequest> items,

        @NotNull(message = "배송 정보는 필수입니다.") @Valid ShippingInfoRequest shippingInfo,

        Long couponId // 쿠폰 ID (선택)
) {
}
