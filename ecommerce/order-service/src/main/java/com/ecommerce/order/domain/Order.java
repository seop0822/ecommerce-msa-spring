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

    /** 주문 상태 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.ORDER_PLACED;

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
     * 상태 변경
     * 
     * @throws IllegalStateException 잘못된 상태 전이 시
     */
    public void changeStatus(OrderStatus newStatus) {
        if (!this.status.canTransitTo(newStatus)) {
            throw new IllegalStateException(
                    String.format("%s 상태에서 %s 상태로 변경할 수 없습니다.",
                            this.status.getDescription(),
                            newStatus.getDescription()));
        }
        this.status = newStatus;
    }

    /**
     * 취소 가능 여부 확인
     */
    public boolean isCancellable() {
        return this.status == OrderStatus.ORDER_PLACED
                || this.status == OrderStatus.PAYMENT_COMPLETED
                || this.status == OrderStatus.SHIPPING_PENDING;
    }
}
