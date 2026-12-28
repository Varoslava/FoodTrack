package com.foodtrack.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.foodtrack.enums.UserRole;

public record LoginResponse(
        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("token_type")
        String tokenType,

        UserInfo user
) {
    public record UserInfo(
            Integer id,
            String name,
            String email,
            UserRole role
    ) {
    }

    @Override
    public String toString() {
        return "LoginResponse[redacted]";
    }
}