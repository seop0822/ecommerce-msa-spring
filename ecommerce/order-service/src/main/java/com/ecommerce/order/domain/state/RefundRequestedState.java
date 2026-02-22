package com.ecommerce.order.domain.state;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;

public class RefundRequestedState extends BaseOrderState {

    // 이 상태에서 관리자 승인 후 환불 완료 처리가 됨
    public void approveRefund(Order order) {
        order.changeState(new RefundCompletedState());
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.REFUND_REQUESTED;
    }
}
