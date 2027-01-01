package com.foodtrack;

import com.foodtrack.entity.User;
import com.foodtrack.entity.UserSession;
import com.foodtrack.enums.AccountStatus;
import com.foodtrack.repository.UserRepository;
import com.foodtrack.repository.UserSessionRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthIntegrationTest {

    private static final String PASSWORD = "TestPassword123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSessionRepository userSessionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldRegisterUserAndHashPassword() throws Exception {
        String email = randomEmail();

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(email, PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        User user = userRepository.findByEmail(email).orElseThrow();

        assertNotEquals(PASSWORD, user.getPasswordHash());
        assertTrue(passwordEncoder.matches(
                PASSWORD,
                user.getPasswordHash()
        ));
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {
        String email = randomEmail();

        register(email);

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(
                                email.toUpperCase(Locale.ROOT),
                                PASSWORD
                        )))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectInvalidRegistration() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("invalid-email", "123")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectWrongPassword() throws Exception {
        String email = randomEmail();

        register(email);

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, "WrongPassword123")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectUnknownUser() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(randomEmail(), PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldLoginAndRevokeSessionAfterLogout() throws Exception {
        String email = randomEmail();

        register(email);

        String token = login(email);
        Jwt jwt = jwtDecoder.decode(token);

        UserSession session = userSessionRepository
                .findByTokenId(jwt.getId())
                .orElseThrow();

        assertNull(session.getRevokedAt());
        assertTrue(session.getExpiresAt().isAfter(Instant.now()));

        mockMvc.perform(post("/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Successfully logged out"));

        entityManager.flush();
        entityManager.clear();

        UserSession revokedSession = userSessionRepository
                .findByTokenId(jwt.getId())
                .orElseThrow();

        assertNotNull(revokedSession.getRevokedAt());

        mockMvc.perform(post("/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectLogoutWithoutToken() throws Exception {
        mockMvc.perform(post("/logout"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void shouldRejectAccessToUnavailableEndpoint() throws Exception {
        String email = randomEmail();

        register(email);

        String token = login(email);

        mockMvc.perform(get("/unavailable-endpoint")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void shouldRejectBlockedUser() throws Exception {
        String email = randomEmail();

        register(email);

        User user = userRepository.findByEmail(email).orElseThrow();
        user.setStatus(AccountStatus.BLOCKED);

        userRepository.saveAndFlush(user);

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectTokenOfDeletedUser() throws Exception {
        String email = randomEmail();

        register(email);

        String token = login(email);

        User user = userRepository.findByEmail(email).orElseThrow();
        user.setDeletedAt(Instant.now());

        userRepository.saveAndFlush(user);

        mockMvc.perform(post("/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldExposeAuthenticationApiDocumentation() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/register'].post").exists())
                .andExpect(jsonPath("$.paths['/login'].post").exists())
                .andExpect(jsonPath("$.paths['/logout'].post").exists())
                .andExpect(jsonPath(
                        "$.components.securitySchemes.bearerAuth.scheme"
                ).value("bearer"));
    }

    private void register(String email) throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(email, PASSWORD)))
                .andExpect(status().isCreated());
    }

    private String login(String email) throws Exception {
        String response = mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isString())
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value(email))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(response, "$.access_token");
    }

    private String randomEmail() {
        return UUID.randomUUID() + "@example.com";
    }

    private String registerBody(String email, String password) {
        return """
                {
                    "name": "Test User",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);
    }

    private String loginBody(String email, String password) {
        return """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);
    }
}