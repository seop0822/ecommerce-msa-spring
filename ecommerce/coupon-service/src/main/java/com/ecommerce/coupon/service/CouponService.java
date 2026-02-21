package com.ecommerce.coupon.service;

import com.ecommerce.coupon.dto.CalculateDiscountRequestDto;
import com.ecommerce.coupon.dto.CalculateDiscountResponseDto;
import com.ecommerce.coupon.dto.CouponResponseDto;
import com.ecommerce.coupon.entity.Coupon;
import com.ecommerce.coupon.entity.CouponType;
import com.ecommerce.coupon.entity.UserCoupon;
import com.ecommerce.coupon.repository.CouponRepository;
import com.ecommerce.coupon.repository.UserCouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final UserCouponRepository userCouponRepository;

    @Transactional
    public void issueCoupon(Long userId, Long couponId) {
        if (userCouponRepository.existsByUserIdAndCouponId(userId, couponId)) {
            throw new IllegalArgumentException("이미 해당 쿠폰을 발급받았습니다.");
        }

        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 쿠폰입니다."));

        if (!coupon.isQuantityAvailable()) {
            throw new IllegalArgumentException("쿠폰이 모두 소진되었습니다.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(coupon.getValidUntil())) {
            throw new IllegalArgumentException("사용 기한이 만료된 쿠폰은 발급받을 수 없습니다.");
        }

        coupon.decreaseQuantity();

        UserCoupon userCoupon = UserCoupon.builder()
                .userId(userId)
                .coupon(coupon)
                .build();

        userCouponRepository.save(userCoupon);
    }

    @Transactional(readOnly = true)
    public List<CouponResponseDto> getUserCoupons(Long userId) {
        return userCouponRepository.findAllByUserId(userId).stream()
                .map(userCoupon -> {
                    Coupon coupon = userCoupon.getCoupon();
                    return new CouponResponseDto(
                            coupon.getId(),
                            coupon.getName(),
                            coupon.getCouponType(),
                            coupon.getDiscountValue(),
                            coupon.getMinOrderAmount(),
                            coupon.getValidFrom(),
                            coupon.getValidUntil(),
                            userCoupon.isUsed());
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CalculateDiscountResponseDto calculateDiscount(CalculateDiscountRequestDto request) {
        UserCoupon userCoupon = userCouponRepository.findByUserIdAndCouponId(request.getUserId(), request.getCouponId())
                .orElseThrow(() -> new IllegalArgumentException("해당 쿠폰을 보유하고 있지 않습니다."));

        if (userCoupon.isUsed()) {
            throw new IllegalArgumentException("이미 사용된 쿠폰입니다.");
        }

        Coupon coupon = userCoupon.getCoupon();
        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidUntil())) {
            throw new IllegalArgumentException("쿠폰 사용 유효기간이 아닙니다.");
        }

        if (request.getOrderAmount().compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new IllegalArgumentException("최소 주문 금액을 충족하지 못했습니다.");
        }

        BigDecimal discountAmount;
        if (coupon.getCouponType() == CouponType.FIXED) {
            discountAmount = coupon.getDiscountValue();
        } else {
            // PERCENTAGE
            discountAmount = request.getOrderAmount()
                    .multiply(coupon.getDiscountValue().divide(BigDecimal.valueOf(100)));
        }

        // 최대 할인금액이 원금보다 크면 안됨
        if (discountAmount.compareTo(request.getOrderAmount()) > 0) {
            discountAmount = request.getOrderAmount();
        }

        BigDecimal finalAmount = request.getOrderAmount().subtract(discountAmount);

        return new CalculateDiscountResponseDto(request.getOrderAmount(), discountAmount, finalAmount);
    }

    @Transactional
    public void useCoupon(Long userId, Long couponId) {
        UserCoupon userCoupon = userCouponRepository.findByUserIdAndCouponId(userId, couponId)
                .orElseThrow(() -> new IllegalArgumentException("해당 쿠폰을 보유하고 있지 않습니다."));

        if (userCoupon.isUsed()) {
            throw new IllegalArgumentException("이미 사용된 쿠폰입니다.");
        }

        Coupon coupon = userCoupon.getCoupon();
        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidUntil())) {
            throw new IllegalArgumentException("쿠폰 사용 유효기간이 아닙니다.");
        }

        userCoupon.markAsUsed();
    }
}
