package com.ecommerce.order.domain.state;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;

public class OrderPlacedState extends BaseOrderState {

    @Override
    public void pay(Order order) {
        order.changeState(new PaymentCompletedState());
    }

    @Override
    public void cancel(Order order) {
        // 결제 대기 상태에서는 위약금 등 없이 즉각 취소 가능
        order.changeState(new CancelledState());
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.ORDER_PLACED;
    }
}
