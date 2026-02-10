package com.ecommerce.order.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 배송 정보 (Embeddable)
 * 
 * Order Entity에 포함되어 저장됩니다.
 * 주문 시점의 배송지 정보를 스냅샷으로 저장합니다.
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShippingInfo {

    @Column(name = "recipient_name")
    private String recipientName; // 수령인 이름

    @Column(name = "recipient_phone")
    private String recipientPhone; // 수령인 전화번호

    @Column(name = "zip_code")
    private String zipCode; // 우편번호

    @Column(name = "address")
    private String address; // 기본 주소

    @Column(name = "address_detail")
    private String addressDetail; // 상세 주소

    @Column(name = "delivery_message")
    private String deliveryMessage; // 배송 메시지

    @Builder
    public ShippingInfo(String recipientName, String recipientPhone,
            String zipCode, String address, String addressDetail,
            String deliveryMessage) {
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.zipCode = zipCode;
        this.address = address;
        this.addressDetail = addressDetail;
        this.deliveryMessage = deliveryMessage;
    }
}
