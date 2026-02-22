package com.ecommerce.order.domain.state;

import com.ecommerce.order.domain.Order;

public abstract class BaseOrderState implements OrderState {

    @Override
    public void pay(Order order) {
        throw new IllegalStateException(getStatus().getDescription() + " 상태에서는 결제를 진행할 수 없습니다.");
    }

    @Override
    public void ship(Order order) {
        throw new IllegalStateException(getStatus().getDescription() + " 상태에서는 배송 처리를 할 수 없습니다.");
    }

    @Override
    public void deliver(Order order) {
        throw new IllegalStateException(getStatus().getDescription() + " 상태에서는 배송 완료 처리를 할 수 없습니다.");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException(getStatus().getDescription() + " 상태에서는 주문을 취소할 수 없습니다.");
    }

    @Override
    public void refund(Order order) {
        throw new IllegalStateException(getStatus().getDescription() + " 상태에서는 환불을 진행할 수 없습니다.");
    }
}
