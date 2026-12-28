package com.foodtrack.controller;

import com.foodtrack.dto.auth.LoginRequest;
import com.foodtrack.dto.auth.LoginResponse;
import com.foodtrack.dto.auth.LogoutResponse;
import com.foodtrack.dto.auth.RegisterRequest;
import com.foodtrack.dto.auth.RegisterResponse;
import com.foodtrack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register a new user")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(
            @Valid @RequestBody RegisterRequest request
    ) {
        return authService.register(request);
    }

    @Operation(summary = "Log in to the account")
    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }

    @Operation(summary = "Log out of the account")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/logout")
    public LogoutResponse logout(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return authService.logout(jwt);
    }
}