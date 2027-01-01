package com.foodtrack;

import com.foodtrack.common.security.JwtProperties;
import com.foodtrack.dto.auth.LoginRequest;
import com.foodtrack.dto.auth.LoginResponse;
import com.foodtrack.dto.auth.RegisterRequest;
import com.foodtrack.dto.auth.UserInfo;
import com.foodtrack.enums.UserRole;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityValidationTest {

    private static final String TEST_SECRET =
            Base64.getEncoder().encodeToString(new byte[32]);

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void shouldAcceptValidJwtProperties() {
        JwtProperties properties = createProperties(
                TEST_SECRET,
                Duration.ofMinutes(15)
        );

        assertTrue(validator.validate(properties).isEmpty());
    }

    @Test
    void shouldRejectNonPositiveTokenLifetime() {
        JwtProperties zeroTtl = createProperties(
                TEST_SECRET,
                Duration.ZERO
        );

        JwtProperties negativeTtl = createProperties(
                TEST_SECRET,
                Duration.ofMinutes(-1)
        );

        assertTrue(validator.validate(zeroTtl).stream()
                .anyMatch(violation -> violation.getPropertyPath()
                        .toString().equals("accessTokenTtlValid")));

        assertTrue(validator.validate(negativeTtl).stream()
                .anyMatch(violation -> violation.getPropertyPath()
                        .toString().equals("accessTokenTtlValid")));
    }

    @Test
    void shouldRejectInvalidJwtSecret() {
        JwtProperties invalidSecret = createProperties(
                "invalid!",
                Duration.ofMinutes(15)
        );

        JwtProperties shortSecret = createProperties(
                "YWJj",
                Duration.ofMinutes(15)
        );

        assertTrue(validator.validate(invalidSecret).stream()
                .anyMatch(violation -> violation.getPropertyPath()
                        .toString().equals("secretValid")));

        assertTrue(validator.validate(shortSecret).stream()
                .anyMatch(violation -> violation.getPropertyPath()
                        .toString().equals("secretValid")));
    }

    @Test
    void shouldNotExposeSensitiveDataInToString() {
        String password = "TestPassword123!";
        String token = "test-access-token";

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword(password);

        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setName("Test User");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword(password);

        LoginResponse loginResponse = new LoginResponse(
                token,
                "Bearer",
                new UserInfo(
                        1,
                        "Test User",
                        "test@example.com",
                        UserRole.USER
                )
        );

        JwtProperties properties = createProperties(
                TEST_SECRET,
                Duration.ofMinutes(15)
        );

        assertFalse(loginRequest.toString().contains(password));
        assertFalse(registerRequest.toString().contains(password));
        assertFalse(loginResponse.toString().contains(token));
        assertFalse(properties.toString().contains(TEST_SECRET));
    }

    private JwtProperties createProperties(
            String secret,
            Duration ttl
    ) {
        return new JwtProperties(
                secret,
                "foodtrack",
                "foodtrack-api",
                ttl
        );
    }
}