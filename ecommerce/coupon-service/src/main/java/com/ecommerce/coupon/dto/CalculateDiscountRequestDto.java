package com.ecommerce.coupon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CalculateDiscountRequestDto {
    private Long userId;
    private Long couponId;
    private BigDecimal orderAmount;
}
