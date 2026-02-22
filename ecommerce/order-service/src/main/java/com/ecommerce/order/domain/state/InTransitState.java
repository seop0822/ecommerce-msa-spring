package com.ecommerce.order.domain.state;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;

public class InTransitState extends BaseOrderState {

    @Override
    public void deliver(Order order) {
        order.changeState(new DeliveredState());
    }

    // 이미 BaseOrderState에 정의된 기본 동작(Exception 던지기)을 그대로 상속받음.
    // 배송 중에는 취소할 수 없음. (cancel 메서드 호출 시 BaseOrderState의 예외 발생)

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.IN_TRANSIT;
    }
}
