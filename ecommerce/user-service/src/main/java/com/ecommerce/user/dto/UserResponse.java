package com.ecommerce.user.dto;

import com.ecommerce.user.domain.User;
import com.ecommerce.common.domain.UserRole;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String email,
        String name,
        String phone,
        UserRole role,
        LocalDateTime createdAt) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getPhone(),
                user.getRole(),
                user.getCreatedAt());
    }
}
