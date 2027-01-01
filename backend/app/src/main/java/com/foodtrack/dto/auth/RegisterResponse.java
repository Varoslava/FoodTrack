package com.foodtrack.dto.auth;

import com.foodtrack.enums.AccountStatus;
import com.foodtrack.enums.UserRole;

public record RegisterResponse(
        Integer id,
        String name,
        String email,
        UserRole role,
        AccountStatus status
) {
}