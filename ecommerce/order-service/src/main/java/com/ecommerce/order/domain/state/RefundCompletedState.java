package com.ecommerce.order.domain.state;

import com.ecommerce.order.domain.OrderStatus;

public class RefundCompletedState extends BaseOrderState {

    // 최종 상태. 무엇도 할 수 없음.

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.REFUND_COMPLETED;
    }
}
