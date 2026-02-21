package com.ecommerce.coupon.dto;

import com.ecommerce.coupon.entity.CouponType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CouponResponseDto {
    private Long id;
    private String name;
    private CouponType couponType;
    private BigDecimal discountValue;
    private BigDecimal minOrderAmount;
    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
    private boolean isUsed;
}
