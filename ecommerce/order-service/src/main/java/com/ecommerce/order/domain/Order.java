package com.ecommerce.order.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.order.domain.state.OrderState;
import com.ecommerce.order.domain.state.OrderPlacedState;
import com.ecommerce.order.domain.state.OrderStateConverter;

/**
 * 주문 Entity
 * 
 * 주문의 메인 엔티티입니다.
 * 하나의 주문은 여러 개의 OrderItem을 가질 수 있습니다.
 */
@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 주문자 ID (User Service의 userId 참조) */
    @Column(nullable = false)
    private Long userId;

    /** 주문 상품 목록 */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    /** 주문 상태 (State Pattern 적용) */
    @Convert(converter = OrderStateConverter.class)
    @Column(name = "status", nullable = false)
    private OrderState state = new OrderPlacedState();

    /** 총 상품 금액 (할인 전) */
    @Column(nullable = false)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /** 할인 금액 */
    @Column(nullable = false)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /** 최종 결제 금액 */
    @Column(nullable = false)
    private BigDecimal finalAmount = BigDecimal.ZERO;

    /** 배송 정보 */
    @Embedded
    private ShippingInfo shippingInfo;

    /** 적용된 쿠폰 ID (nullable) */
    private Long couponId;

    /** 주문 일시 */
    @Column(nullable = false)
    private LocalDateTime orderedAt;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Builder
    public Order(Long userId, ShippingInfo shippingInfo, Long couponId) {
        this.userId = userId;
        this.shippingInfo = shippingInfo;
        this.couponId = couponId;
        this.orderedAt = LocalDateTime.now();
    }

    /**
     * 주문 상품 추가
     */
    public void addOrderItem(OrderItem item) {
        this.orderItems.add(item);
        item.setOrder(this);
        calculateAmounts();
    }

    /**
     * 금액 계산
     */
    private void calculateAmounts() {
        this.totalAmount = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.finalAmount = this.totalAmount.subtract(this.discountAmount);
    }

    /**
     * 할인 적용
     */
    public void applyDiscount(BigDecimal discount) {
        this.discountAmount = discount;
        this.finalAmount = this.totalAmount.subtract(this.discountAmount);
    }

    /**
     * 총 상품 금액 차감 (부분 취소 시)
     */
    public void subtractTotalAmount(BigDecimal amountToSubtract) {
        this.totalAmount = this.totalAmount.subtract(amountToSubtract);
        // 쿠폰 처리 정책에 따라 복잡해질 수 있으나, 간소화를 위해 할인금액은 그대로 두고 결제금액만 뺌
        this.finalAmount = this.finalAmount.subtract(amountToSubtract);
    }

    /**
     * 상태 변경 (내부 State 클래스용)
     */
    public void changeState(OrderState newState) {
        this.state = newState;
    }

    // --- State 위임 메서드 ---
    public void pay() {
        this.state.pay(this);
    }

    public void ship() {
        this.state.ship(this);
    }

    public void deliver() {
        this.state.deliver(this);
    }

    public void cancel() {
        this.state.cancel(this);
    }

    public void refund() {
        this.state.refund(this);
    }

    /**
     * 취소 가능 여부 확인 (State 판단)
     */
    public boolean isCancellable() {
        try {
            // 임시 복제본이나, 가상 동작을 수행해볼수 없으므로
            // 단순 현재 상태 확인으로 대체
            OrderStatus current = this.state.getStatus();
            return current == OrderStatus.ORDER_PLACED
                    || current == OrderStatus.PAYMENT_COMPLETED
                    || current == OrderStatus.SHIPPING_PENDING;
        } catch (Exception e) {
            return false;
        }
    }
}
