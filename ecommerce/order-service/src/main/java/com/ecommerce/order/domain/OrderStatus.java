package com.ecommerce.order.domain;

/**
 * 주문 상태 Enum
 * 
 * 주문 생성부터 환불 완료까지 9가지 상태를 정의합니다.
 * 각 상태는 다음 상태로의 전이 규칙을 가집니다.
 */
public enum OrderStatus {

    /** 주문 접수 - 초기 상태 */
    ORDER_PLACED("주문 접수"),

    /** 결제 완료 - 결제가 성공적으로 처리됨 */
    PAYMENT_COMPLETED("결제 완료"),

    /** 배송 준비중 - 상품 포장 및 출고 준비 */
    SHIPPING_PENDING("배송 준비중"),

    /** 배송중 - 택배사에 인계됨 */
    IN_TRANSIT("배송중"),

    /** 배송 완료 - 고객에게 전달됨 */
    DELIVERED("배송 완료"),

    /** 취소 신청 - 고객이 취소를 요청함 */
    CANCELLATION_REQUESTED("취소 신청"),

    /** 취소 승인 - 취소가 승인됨 */
    CANCELLATION_APPROVED("취소 승인"),

    /** 환불 신청 - 고객이 환불을 요청함 */
    REFUND_REQUESTED("환불 신청"),

    /** 환불 완료 - 환불 처리 완료 */
    REFUND_COMPLETED("환불 완료");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 현재 상태에서 대상 상태로 전이 가능한지 검증
     */
    public boolean canTransitTo(OrderStatus target) {
        return switch (this) {
            case ORDER_PLACED -> target == PAYMENT_COMPLETED || target == CANCELLATION_REQUESTED;
            case PAYMENT_COMPLETED -> target == SHIPPING_PENDING || target == CANCELLATION_REQUESTED;
            case SHIPPING_PENDING -> target == IN_TRANSIT || target == CANCELLATION_REQUESTED;
            case IN_TRANSIT -> target == DELIVERED;
            case DELIVERED -> target == REFUND_REQUESTED;
            case CANCELLATION_REQUESTED -> target == CANCELLATION_APPROVED;
            case REFUND_REQUESTED -> target == REFUND_COMPLETED;
            default -> false;
        };
    }
}
