package com.ecommerce.order.domain.state;

import com.ecommerce.order.domain.OrderStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class OrderStateConverter implements AttributeConverter<OrderState, String> {

    @Override
    public String convertToDatabaseColumn(OrderState state) {
        if (state == null) {
            return null;
        }
        return state.getStatus().name();
    }

    @Override
    public OrderState convertToEntityAttribute(String statusName) {
        if (statusName == null) {
            return null;
        }

        OrderStatus status = OrderStatus.valueOf(statusName);
        return switch (status) {
            case ORDER_PLACED -> new OrderPlacedState();
            case PAYMENT_COMPLETED -> new PaymentCompletedState();
            case IN_TRANSIT -> new InTransitState();
            case DELIVERED -> new DeliveredState();
            case CANCELLATION_APPROVED -> new CancelledState();
            case REFUND_REQUESTED -> new RefundRequestedState();
            case REFUND_COMPLETED -> new RefundCompletedState();
            // 임시 매핑. Enum 에 있는 SHIPPING_PENDING, CANCELLATION_REQUESTED 등은 간소화를 위해 무시하거나 매핑
            // 가능
            default -> new OrderPlacedState();
        };
    }
}
