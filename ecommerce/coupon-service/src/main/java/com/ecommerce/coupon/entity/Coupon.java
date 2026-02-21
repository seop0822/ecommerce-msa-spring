package com.ecommerce.coupon.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CouponType couponType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discountValue;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal minOrderAmount;

    @Column(nullable = false)
    private LocalDateTime validFrom;

    @Column(nullable = false)
    private LocalDateTime validUntil;

    /**
     * 최대 잔여 발급 가능 수량 (선착순 쿠폰 등)
     * null 인 경우 무제한 발급 가능으로 간주.
     */
    @Column(name = "quantity")
    private Integer quantity;

    @Builder
    public Coupon(String name, CouponType couponType, BigDecimal discountValue,
            BigDecimal minOrderAmount, LocalDateTime validFrom, LocalDateTime validUntil, Integer quantity) {
        this.name = name;
        this.couponType = couponType;
        this.discountValue = discountValue;
        this.minOrderAmount = minOrderAmount;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.quantity = quantity;
    }

    // 발급 시 수량 차감
    public void decreaseQuantity() {
        if (this.quantity != null && this.quantity > 0) {
            this.quantity--;
        }
    }

    public boolean isQuantityAvailable() {
        return this.quantity == null || this.quantity > 0;
    }
}
