package com.ecommerce.coupon.service;

import com.ecommerce.coupon.dto.CalculateDiscountRequestDto;
import com.ecommerce.coupon.dto.CalculateDiscountResponseDto;
import com.ecommerce.coupon.entity.Coupon;
import com.ecommerce.coupon.entity.CouponType;
import com.ecommerce.coupon.entity.UserCoupon;
import com.ecommerce.coupon.repository.CouponRepository;
import com.ecommerce.coupon.repository.UserCouponRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @InjectMocks
    private CouponService couponService;

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private UserCouponRepository userCouponRepository;

    @Test
    @DisplayName("정액 쿠폰(FIXED) 적용 시 할인 금액이 정상 차감된다")
    void calculateDiscount_FixedCoupon() {
        // given
        Coupon coupon = Coupon.builder()
                .name("5000원 할인 쿠폰")
                .couponType(CouponType.FIXED)
                .discountValue(BigDecimal.valueOf(5000))
                .minOrderAmount(BigDecimal.valueOf(10000))
                .validFrom(LocalDateTime.now().minusDays(1))
                .validUntil(LocalDateTime.now().plusDays(1))
                .build();
        UserCoupon userCoupon = UserCoupon.builder()
                .userId(1L)
                .coupon(coupon)
                .build();

        given(userCouponRepository.findByUserIdAndCouponId(1L, 1L))
                .willReturn(Optional.of(userCoupon));

        CalculateDiscountRequestDto request = new CalculateDiscountRequestDto(1L, 1L, BigDecimal.valueOf(30000));

        // when
        CalculateDiscountResponseDto response = couponService.calculateDiscount(request);

        // then
        assertThat(response.getOriginalAmount()).isEqualByComparingTo(BigDecimal.valueOf(30000));
        assertThat(response.getDiscountAmount()).isEqualByComparingTo(BigDecimal.valueOf(5000));
        assertThat(response.getFinalAmount()).isEqualByComparingTo(BigDecimal.valueOf(25000));
    }

    @Test
    @DisplayName("정률 쿠폰(PERCENTAGE) 적용 시 퍼센트 기반 할인이 정상 계산된다")
    void calculateDiscount_PercentageCoupon() {
        // given
        Coupon coupon = Coupon.builder()
                .name("10% 할인 쿠폰")
                .couponType(CouponType.PERCENTAGE)
                .discountValue(BigDecimal.valueOf(10))
                .minOrderAmount(BigDecimal.valueOf(10000))
                .validFrom(LocalDateTime.now().minusDays(1))
                .validUntil(LocalDateTime.now().plusDays(1))
                .build();
        UserCoupon userCoupon = UserCoupon.builder()
                .userId(1L)
                .coupon(coupon)
                .build();

        given(userCouponRepository.findByUserIdAndCouponId(1L, 2L))
                .willReturn(Optional.of(userCoupon));

        CalculateDiscountRequestDto request = new CalculateDiscountRequestDto(1L, 2L, BigDecimal.valueOf(30000));

        // when
        CalculateDiscountResponseDto response = couponService.calculateDiscount(request);

        // then
        assertThat(response.getOriginalAmount()).isEqualByComparingTo(BigDecimal.valueOf(30000));
        assertThat(response.getDiscountAmount()).isEqualByComparingTo(BigDecimal.valueOf(3000)); // 30000 * 10%
        assertThat(response.getFinalAmount()).isEqualByComparingTo(BigDecimal.valueOf(27000));
    }

    @Test
    @DisplayName("유효기간이 지난 쿠폰 적용 시 예외가 발생한다")
    void calculateDiscount_ExpiredCoupon() {
        // given
        Coupon coupon = Coupon.builder()
                .name("어제 만료된 쿠폰")
                .couponType(CouponType.FIXED)
                .discountValue(BigDecimal.valueOf(5000))
                .minOrderAmount(BigDecimal.valueOf(10000))
                .validFrom(LocalDateTime.now().minusDays(5))
                .validUntil(LocalDateTime.now().minusDays(1)) // 만료됨
                .build();
        UserCoupon userCoupon = UserCoupon.builder()
                .userId(1L)
                .coupon(coupon)
                .build();

        given(userCouponRepository.findByUserIdAndCouponId(anyLong(), anyLong()))
                .willReturn(Optional.of(userCoupon));

        CalculateDiscountRequestDto request = new CalculateDiscountRequestDto(1L, 1L, BigDecimal.valueOf(30000));

        // when & then
        assertThatThrownBy(() -> couponService.calculateDiscount(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("쿠폰 사용 유효기간이 아닙니다.");
    }

    @Test
    @DisplayName("이미 사용한 쿠폰 적용 시 예외가 발생한다")
    void calculateDiscount_AlreadyUsedCoupon() {
        // given
        Coupon coupon = Coupon.builder()
                .name("이미 사용한 쿠폰")
                .couponType(CouponType.FIXED)
                .discountValue(BigDecimal.valueOf(5000))
                .minOrderAmount(BigDecimal.valueOf(10000))
                .validFrom(LocalDateTime.now().minusDays(1))
                .validUntil(LocalDateTime.now().plusDays(1))
                .build();
        UserCoupon userCoupon = UserCoupon.builder()
                .userId(1L)
                .coupon(coupon)
                .build();
        userCoupon.markAsUsed(); // 강제로 사용 처리

        given(userCouponRepository.findByUserIdAndCouponId(anyLong(), anyLong()))
                .willReturn(Optional.of(userCoupon));

        CalculateDiscountRequestDto request = new CalculateDiscountRequestDto(1L, 1L, BigDecimal.valueOf(30000));

        // when & then
        assertThatThrownBy(() -> couponService.calculateDiscount(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("이미 사용된 쿠폰입니다.");
    }

    @Test
    @DisplayName("최소 주문 금액 미달 시 쿠폰 적용 불가 예외가 발생한다")
    void calculateDiscount_UnderMinOrderAmount() {
        // given
        Coupon coupon = Coupon.builder()
                .name("3만원 이상 구매시 5천원 할인")
                .couponType(CouponType.FIXED)
                .discountValue(BigDecimal.valueOf(5000))
                .minOrderAmount(BigDecimal.valueOf(30000)) // 최소 3만원
                .validFrom(LocalDateTime.now().minusDays(1))
                .validUntil(LocalDateTime.now().plusDays(1))
                .build();
        UserCoupon userCoupon = UserCoupon.builder()
                .userId(1L)
                .coupon(coupon)
                .build();

        given(userCouponRepository.findByUserIdAndCouponId(anyLong(), anyLong()))
                .willReturn(Optional.of(userCoupon));

        // 2만원만 주문
        CalculateDiscountRequestDto request = new CalculateDiscountRequestDto(1L, 1L, BigDecimal.valueOf(20000));

        // when & then
        assertThatThrownBy(() -> couponService.calculateDiscount(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("최소 주문 금액을 충족하지 못했습니다.");
    }
}
