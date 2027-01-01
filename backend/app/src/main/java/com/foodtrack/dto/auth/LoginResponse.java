package com.foodtrack.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LoginResponse(
        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("token_type")
        String tokenType,

        UserInfo user
) {
    @Override
    public String toString() {
        return "LoginResponse[redacted]";
    }
}