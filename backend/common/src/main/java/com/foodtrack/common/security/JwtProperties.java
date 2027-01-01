package com.foodtrack.common.security;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.Base64;

@Validated
@ConfigurationProperties(prefix = "foodtrack.jwt")
public record JwtProperties(
        @NotBlank String secret,
        @NotBlank String issuer,
        @NotBlank String audience,
        @NotNull Duration accessTokenTtl
) {

    @AssertTrue(message = "JWT access token TTL must be positive")
    public boolean isAccessTokenTtlValid() {
        return accessTokenTtl == null
                || (!accessTokenTtl.isZero()
                && !accessTokenTtl.isNegative());
    }

    @AssertTrue(message = "JWT secret must be Base64 encoded and contain at least 32 bytes")
    public boolean isSecretValid() {
        if (secret == null || secret.isBlank()) {
            return true;
        }

        try {
            return Base64.getDecoder().decode(secret).length >= 32;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    @Override
    public String toString() {
        return "JwtProperties[secret=REDACTED]";
    }
}