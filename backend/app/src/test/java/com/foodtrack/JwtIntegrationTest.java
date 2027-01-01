package com.foodtrack;

import com.foodtrack.common.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class JwtIntegrationTest {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Test
    void shouldGenerateAndValidateToken() {
        Jwt generated = jwtService.generateAccessToken(
                1, "USER"
        );

        Jwt decoded = jwtDecoder.decode(
                generated.getTokenValue()
        );

        assertEquals("1", decoded.getSubject());
        assertEquals("USER", decoded.getClaimAsString("role"));
        assertNotNull(decoded.getId());
        assertEquals(generated.getId(), decoded.getId());

        assertTrue(
                decoded.getExpiresAt()
                        .isAfter(decoded.getIssuedAt())
        );
    }

    @Test
    void shouldRejectModifiedToken() {
        Jwt token = jwtService.generateAccessToken(
                1, "USER"
        );

        String[] parts = token.getTokenValue().split("\\.");

        String signature = parts[2];

        char replacement = signature.charAt(0) == 'A'
                ? 'B' : 'A';

        parts[2] = replacement + signature.substring(1);

        String modifiedToken = String.join(".", parts);

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(modifiedToken)
        );
    }
}