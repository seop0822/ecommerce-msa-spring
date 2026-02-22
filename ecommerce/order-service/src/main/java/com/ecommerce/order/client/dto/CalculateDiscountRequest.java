package com.ecommerce.order.client.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CalculateDiscountRequest {
    private Long userId;
    private Long couponId;
    private BigDecimal orderAmount;
}
