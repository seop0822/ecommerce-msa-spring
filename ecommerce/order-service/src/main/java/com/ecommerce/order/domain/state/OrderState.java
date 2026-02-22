package com.ecommerce.order.domain.state;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;

public interface OrderState {
    void pay(Order order);

    void ship(Order order);

    void deliver(Order order);

    void cancel(Order order);

    void refund(Order order);

    OrderStatus getStatus();
}
