package com.foodtrack.security;

import com.foodtrack.common.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Component
public class SecurityExceptionHandler
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectProvider<HandlerExceptionResolver> exceptionResolver;

    private final BearerTokenAuthenticationEntryPoint authenticationEntryPoint =
            new BearerTokenAuthenticationEntryPoint();

    private final BearerTokenAccessDeniedHandler accessDeniedHandler =
            new BearerTokenAccessDeniedHandler();

    public SecurityExceptionHandler(
            @Qualifier("handlerExceptionResolver")
            ObjectProvider<HandlerExceptionResolver> exceptionResolver
    ) {
        this.exceptionResolver = exceptionResolver;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) {
        authenticationEntryPoint.commence(request, response, exception);

        HttpStatus status = HttpStatus.valueOf(response.getStatus());

        exceptionResolver.getObject().resolveException(
                request,
                response,
                null,
                new ApiException(
                        status,
                        status == HttpStatus.BAD_REQUEST
                                ? "INVALID_AUTHENTICATION_REQUEST"
                                : "UNAUTHORIZED",
                        status == HttpStatus.BAD_REQUEST
                                ? "Invalid authentication request"
                                : "Authentication required or token is invalid"
                )
        );
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception
    ) {
        accessDeniedHandler.handle(request, response, exception);

        exceptionResolver.getObject().resolveException(
                request,
                response,
                null,
                new ApiException(
                        HttpStatus.FORBIDDEN,
                        "ACCESS_DENIED",
                        "Access denied"
                )
        );
    }
}