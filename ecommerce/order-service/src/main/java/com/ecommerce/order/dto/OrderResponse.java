package com.ecommerce.order.dto;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 주문 응답 DTO
 */
public record OrderResponse(
                Long id,
                Long userId,
                OrderStatus status,
                String statusDescription,
                BigDecimal totalAmount,
                BigDecimal discountAmount,
                BigDecimal finalAmount,
                List<OrderItemResponse> items,
                ShippingInfoResponse shippingInfo,
                LocalDateTime orderedAt) {
        public static OrderResponse from(Order order) {
                return new OrderResponse(
                                order.getId(),
                                order.getUserId(),
                                order.getState().getStatus(),
                                order.getState().getStatus().getDescription(),
                                order.getTotalAmount(),
                                order.getDiscountAmount(),
                                order.getFinalAmount(),
                                order.getOrderItems().stream()
                                                .map(OrderItemResponse::from)
                                                .toList(),
                                ShippingInfoResponse.from(order.getShippingInfo()),
                                order.getOrderedAt());
        }
}
