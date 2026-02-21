package com.ecommerce.coupon.controller;

import com.ecommerce.coupon.dto.CalculateDiscountRequestDto;
import com.ecommerce.coupon.dto.CalculateDiscountResponseDto;
import com.ecommerce.coupon.dto.CouponResponseDto;
import com.ecommerce.coupon.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    // TODO: 원래는 Header에 있는 토큰에서 userId를 추출해야 하지만, 테스트를 위해 RequestParam/PathVariable
    // 로 임시 구현
    @PostMapping("/{couponId}/issue")
    public ResponseEntity<Void> issueCoupon(@RequestHeader("X-User-Id") Long userId, @PathVariable Long couponId) {
        couponService.issueCoupon(userId, couponId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<List<CouponResponseDto>> getMyCoupons(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(couponService.getUserCoupons(userId));
    }

    @PostMapping("/calculate")
    public ResponseEntity<CalculateDiscountResponseDto> calculateDiscount(
            @RequestBody CalculateDiscountRequestDto request) {
        return ResponseEntity.ok(couponService.calculateDiscount(request));
    }

    @PostMapping("/{couponId}/use")
    public ResponseEntity<Void> useCoupon(@RequestHeader("X-User-Id") Long userId, @PathVariable Long couponId) {
        couponService.useCoupon(userId, couponId);
        return ResponseEntity.ok().build();
    }
}
