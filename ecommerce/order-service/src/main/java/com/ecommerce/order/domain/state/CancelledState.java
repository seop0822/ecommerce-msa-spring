package com.ecommerce.order.domain.state;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;

public class CancelledState extends BaseOrderState {

    // 이미 전이의 종단점이므로 다른 상태로 갈 수 없음 (기본 Exception 발생)

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CANCELLATION_APPROVED;
    }
}
