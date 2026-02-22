package com.ecommerce.order.domain.state;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;

public class PaymentCompletedState extends BaseOrderState {

    @Override
    public void ship(Order order) {
        // 결제 완료 후, 배송 준비중 상태를 생략하거나 배송 중 상태로 바로 넘어가는 로직 등 적용 가능. (여기서는 간단히 배송 중으로 전환)
        order.changeState(new InTransitState());
    }

    @Override
    public void cancel(Order order) {
        // 결제가 완료되었으므로, 여기서 PG사 환불 로직을 호출하거나 환불 이벤트 발행 후 취소 상태로 변경해야 함.
        order.changeState(new CancelledState());
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.PAYMENT_COMPLETED;
    }
}
