package com.ecommerce.user.dto;

/**
 * 로그인 성공 응답 DTO
 */
public record LoginResponse(
        String accessToken,
        String refreshToken,
        Long userId,
        String email,
        String role) {
}
