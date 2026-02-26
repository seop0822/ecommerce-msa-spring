package com.ecommerce.order.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 주문 상품 Entity
 * 
 * 주문 시점의 상품 정보를 스냅샷으로 저장합니다.
 * 상품 가격이 변경되어도 주문 당시의 가격이 유지됩니다.
 */
@Entity
@Table(name = "order_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 주문 (N:1) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /** 상품 ID (Product Service의 productId 참조) */
    @Column(nullable = false)
    private Long productId;

    /** 주문 시점의 상품명 (스냅샷) */
    @Column(nullable = false)
    private String productName;

    /** 주문 시점의 상품 가격 (스냅샷) */
    @Column(nullable = false)
    private BigDecimal price;

    /** 주문 수량 */
    @Column(nullable = false)
    private Integer quantity;

    /** 선택한 옵션 (JSON 형식) */
    @Column(columnDefinition = "TEXT")
    private String selectedOptions;

    @Column(nullable = false)
    private int canceledQuantity = 0;

    @CreatedDate
    private LocalDateTime createdAt;

    @Builder
    public OrderItem(Long productId, String productName, BigDecimal price,
            Integer quantity, String selectedOptions) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.selectedOptions = selectedOptions;
    }

    void setOrder(Order order) {
        this.order = order;
    }

    public void cancel(int cancelCount) {
        if (cancelCount <= 0) {
            throw new IllegalStateException("취소 수량은 0보다 커야 합니다.");
        }

        int remainingQuantity = this.quantity - this.canceledQuantity;
        if (cancelCount > remainingQuantity) {
            throw new IllegalArgumentException("취소할 수 있는 수량을 초과했습니다.");
        }
    }

    /**
     * 소계 계산 (가격 × 수량)
     */
    public BigDecimal getSubtotal() {
        return this.price.multiply(BigDecimal.valueOf(this.quantity));
    }
}
