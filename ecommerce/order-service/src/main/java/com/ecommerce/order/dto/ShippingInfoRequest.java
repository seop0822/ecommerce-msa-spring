package com.ecommerce.order.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 배송 정보 요청 DTO
 */
public record ShippingInfoRequest(

        @NotBlank(message = "수령인 이름은 필수입니다.") String recipientName,

        @NotBlank(message = "수령인 연락처는 필수입니다.") String recipientPhone,

        @NotBlank(message = "우편번호는 필수입니다.") String zipCode,

        @NotBlank(message = "주소는 필수입니다.") String address,

        String addressDetail, // 상세 주소 (선택)

        String deliveryMessage // 배송 메시지 (선택)
) {
}
