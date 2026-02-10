package com.ecommerce.order.dto;

import com.ecommerce.order.domain.ShippingInfo;

/**
 * 배송 정보 응답 DTO
 */
public record ShippingInfoResponse(
        String recipientName,
        String recipientPhone,
        String zipCode,
        String address,
        String addressDetail,
        String deliveryMessage) {
    public static ShippingInfoResponse from(ShippingInfo info) {
        if (info == null)
            return null;
        return new ShippingInfoResponse(
                info.getRecipientName(),
                info.getRecipientPhone(),
                info.getZipCode(),
                info.getAddress(),
                info.getAddressDetail(),
                info.getDeliveryMessage());
    }
}
