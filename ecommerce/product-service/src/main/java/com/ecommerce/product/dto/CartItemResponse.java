package com.ecommerce.product.dto;

import com.ecommerce.product.domain.CartItem;

public record CartItemResponse(
        Long id,
        Long productId,
        String productName,
        java.math.BigDecimal price,
        Integer quantity,
        java.math.BigDecimal totalPrice) {
    public static CartItemResponse from(CartItem item) {
        return new CartItemResponse(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getPrice(),
                item.getQuantity(),
                item.getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())) // totalPrice -> multiply
        );
    }
}
