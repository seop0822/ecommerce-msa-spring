package com.ecommerce.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 공통
    INVALID_INPUT(400, "잘못된 입력입니다."),
    UNAUTHORIZED(401, "인증이 필요합니다."),
    FORBIDDEN(403, "접근 권한이 없습니다."),
    NOT_FOUND(404, "리소스를 찾을 수 없습니다."),
    INTERNAL_ERROR(500, "서버 내부 오류가 발생했습니다."),
    LOCK_ACQUISITION_FAILED(500, "시스템 지연으로 요청을 처리하지 못했습니다. 다시 시도해주세요."),

    // 회원
    USER_NOT_FOUND(404, "사용자를 찾을 수 없습니다."),
    EMAIL_ALREADY_EXISTS(409, "이미 존재하는 이메일입니다."),
    INVALID_PASSWORD(401, "비밀번호가 일치하지 않습니다."),

    // 상품
    PRODUCT_NOT_FOUND(404, "상품을 찾을 수 없습니다."),
    CATEGORY_NOT_FOUND(404, "카테고리를 찾을 수 없습니다."),
    INSUFFICIENT_STOCK(400, "재고가 부족합니다."),

    // 주문
    ORDER_NOT_FOUND(404, "주문을 찾을 수 없습니다."),
    INVALID_ORDER_STATUS(400, "잘못된 주문 상태입니다."),
    CART_EMPTY(400, "장바구니가 비어있습니다."),
    CART_NOT_FOUND(404, "장바구니를 찾을 수 없습니다."),

    // 쿠폰
    COUPON_NOT_FOUND(404, "쿠폰을 찾을 수 없습니다."),
    COUPON_EXPIRED(400, "만료된 쿠폰입니다."),
    COUPON_NOT_APPLICABLE(400, "사용 조건에 맞지 않는 쿠폰입니다."),

    // 결제
    PAYMENT_FAILED(400, "결제에 실패했습니다."),
    REFUND_FAILED(400, "환불에 실패했습니다.");

    private final int status;
    private final String message;
}
