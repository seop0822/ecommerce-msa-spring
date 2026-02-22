package com.ecommerce.order.client;

import com.ecommerce.order.client.dto.CalculateDiscountRequest;
import com.ecommerce.order.client.dto.CalculateDiscountResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "coupon-service", url = "${application.config.coupon-url}")
public interface CouponServiceClient {

    @PostMapping("/api/coupons/calculate")
    CalculateDiscountResponse calculateDiscount(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody CalculateDiscountRequest request);

    @PostMapping("/api/coupons/{couponId}/use")
    void useCoupon(
            @PathVariable("couponId") Long couponId,
            @RequestHeader("X-User-Id") Long userId);
}
