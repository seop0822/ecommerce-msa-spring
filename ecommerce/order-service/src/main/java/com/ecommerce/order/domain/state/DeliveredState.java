package com.ecommerce.order.domain.state;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;

public class DeliveredState extends BaseOrderState {

    @Override
    public void refund(Order order) {
        // 배송 완료 후, 상품에 하자가 있거나 단순변심으로 환불 요청
        order.changeState(new RefundRequestedState());
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.DELIVERED;
    }
}
