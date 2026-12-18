package com.example.saga.common.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;
import java.time.Instant;

/**
 * Returns HTTP 401 Unauthorized (instead of Spring Security's default 403 Forbidden)
 * when a request is missing a valid Bearer JWT.
 */
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        String body = """
                {"status":401,"error":"Unauthorized","message":"Missing, invalid, or expired JWT token","timestamp":"%s"}
                """.formatted(Instant.now());
        response.getWriter().write(body);
    }
}
