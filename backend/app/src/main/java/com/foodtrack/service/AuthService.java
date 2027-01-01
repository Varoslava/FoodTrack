package com.foodtrack.service;

import com.foodtrack.common.exception.ApiException;
import com.foodtrack.common.security.JwtService;
import com.foodtrack.dto.auth.LoginRequest;
import com.foodtrack.dto.auth.LoginResponse;
import com.foodtrack.dto.auth.LogoutResponse;
import com.foodtrack.dto.auth.RegisterRequest;
import com.foodtrack.dto.auth.RegisterResponse;
import com.foodtrack.entity.User;
import com.foodtrack.entity.UserSession;
import com.foodtrack.enums.AccountStatus;
import com.foodtrack.enums.UserRole;
import com.foodtrack.mapper.UserMapper;
import com.foodtrack.repository.UserRepository;
import com.foodtrack.repository.UserSessionRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final String dummyPasswordHash;

    public AuthService(
            UserRepository userRepository,
            UserSessionRepository userSessionRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.userSessionRepository = userSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.dummyPasswordHash =
                passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());

        if (email.length() > 255) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_EMAIL",
                    "Invalid email address"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw emailAlreadyExists();
        }

        validatePasswordLength(request.getPassword());

        User user = new User();
        user.setName(request.getName().strip());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.USER);
        user.setStatus(AccountStatus.ACTIVE);

        try {
            return userMapper.toRegisterResponse(
                    userRepository.saveAndFlush(user)
            );
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && "users_email_key".equals(violation.getConstraintName())) {
                throw emailAlreadyExists();
            }

            throw exception;
        }
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());

        validatePasswordLength(request.getPassword());

        User user = userRepository.findByEmail(email).orElse(null);

        String hash = user == null
                ? dummyPasswordHash
                : user.getPasswordHash();

        boolean passwordMatches =
                passwordEncoder.matches(request.getPassword(), hash);

        if (user == null
                || !passwordMatches
                || user.getStatus() != AccountStatus.ACTIVE
                || user.getDeletedAt() != null) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "INVALID_CREDENTIALS",
                    "Invalid email or password"
            );
        }

        Jwt jwt = jwtService.generateAccessToken(
                user.getId(),
                user.getRole().name()
        );

        UserSession session = new UserSession();
        session.setUser(user);
        session.setTokenId(jwt.getId());
        session.setExpiresAt(jwt.getExpiresAt());

        userSessionRepository.save(session);

        return new LoginResponse(
                jwt.getTokenValue(),
                "Bearer",
                userMapper.toUserInfo(user)
        );
    }

    @Transactional
    public LogoutResponse logout(Jwt jwt) {
        userSessionRepository.findByTokenId(jwt.getId())
                .filter(session -> session.getRevokedAt() == null)
                .ifPresent(session -> session.setRevokedAt(Instant.now()));

        return new LogoutResponse("Successfully logged out");
    }

    @Transactional(readOnly = true)
    public UserRole requireActiveSession(Jwt jwt) {
        UserSession session = userSessionRepository
                .findByTokenId(jwt.getId())
                .orElseThrow(this::invalidSession);

        User user = session.getUser();

        if (session.getRevokedAt() != null
                || !session.getExpiresAt().isAfter(Instant.now())
                || !user.getId().toString().equals(jwt.getSubject())
                || user.getStatus() != AccountStatus.ACTIVE
                || user.getDeletedAt() != null) {
            throw invalidSession();
        }

        return user.getRole();
    }

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private void validatePasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_PASSWORD_LENGTH",
                    "Password must not exceed 72 bytes"
            );
        }
    }

    private ApiException emailAlreadyExists() {
        return new ApiException(
                HttpStatus.CONFLICT,
                "EMAIL_ALREADY_EXISTS",
                "Email is already registered"
        );
    }

    private OAuth2AuthenticationException invalidSession() {
        return new OAuth2AuthenticationException(
                new OAuth2Error("invalid_token"),
                "Invalid or expired session"
        );
    }
}