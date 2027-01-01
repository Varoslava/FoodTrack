package com.foodtrack.dto.auth;

import com.foodtrack.enums.UserRole;

public record UserInfo(
        Integer id,
        String name,
        String email,
        UserRole role
) {
}