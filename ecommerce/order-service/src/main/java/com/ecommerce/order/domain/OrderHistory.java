package com.ecommerce.order.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 주문 이력 Entity
 * 
 * 주문 상태가 변경될 때마다 이력을 기록합니다.
 * 누가, 언제, 어떤 상태에서 어떤 상태로 변경했는지 추적합니다.
 */
@Entity
@Table(name = "order_histories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class OrderHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 주문 ID */
    @Column(nullable = false)
    private Long orderId;

    /** 이전 상태 */
    @Enumerated(EnumType.STRING)
    private OrderStatus previousStatus;

    /** 변경된 상태 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus newStatus;

    /** 변경 사유 */
    private String reason;

    /** 변경한 사용자 ID */
    private Long changedBy;

    /** 변경 일시 */
    @CreatedDate
    private LocalDateTime changedAt;

    @Builder
    public OrderHistory(Long orderId, OrderStatus previousStatus,
            OrderStatus newStatus, String reason, Long changedBy) {
        this.orderId = orderId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.reason = reason;
        this.changedBy = changedBy;
    }
}
