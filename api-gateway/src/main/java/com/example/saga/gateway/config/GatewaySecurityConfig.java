package com.example.saga.gateway.config;

import com.example.saga.common.security.CorsConfigHelper;
import com.example.saga.common.security.JwtAuthenticationEntryPoint;
import com.example.saga.common.security.JwtAuthenticationFilter;
import com.example.saga.common.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Centralized JWT Verification & CORS at API Gateway (port 8080).
 * Public endpoints pass through; protected endpoints require a valid Bearer JWT before forwarding.
 */
@Configuration
public class GatewaySecurityConfig {

    @Bean
    public JwtService jwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-expiration-ms}") long accessExpMs,
            @Value("${app.jwt.refresh-token-expiration-ms}") long refreshExpMs
    ) {
        return new JwtService(secret, accessExpMs, refreshExpMs);
    }

    @Bean
    public SecurityFilterChain gatewaySecurityFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(CorsConfigHelper.defaultCorsSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new JwtAuthenticationEntryPoint()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/refresh",
                                "/api/auth/logout"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/products/**", "/api/inventory/**").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
