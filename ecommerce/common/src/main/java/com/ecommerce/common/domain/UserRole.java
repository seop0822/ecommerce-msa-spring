package com.ecommerce.common.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * User Role Enum (Common Module)
 */
@Getter
@RequiredArgsConstructor
public enum UserRole {

    USER("User"),
    ADMIN("Admin");

    private final String description;
}
