package com.petmily.global.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petmily.global.response.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.petmily.global.exception.CommonErrorCode;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;

import java.util.Base64;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
class SecurityConfig {
    @Bean
    JwtDecoder decoder(@Value("${JWT_SECRET}") String secret) {
        byte[] key = Base64.getDecoder().decode(secret);
        if (key.length < 32) throw new IllegalArgumentException("JWT_SECRET requires at least 32 bytes");
        return NimbusJwtDecoder.withSecretKey(new SecretKeySpec(key, "HmacSHA256")).build();
    }

    @Bean
    @Order(1)
    @Profile("oauth")
    SecurityFilterChain login(HttpSecurity http) throws Exception {
        return http.securityMatcher("/oauth2/**", "/login/**")
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .oauth2Login(login -> login.successHandler((request, response, auth) -> {
                request.getSession().invalidate();
                response.setStatus(204);
            })).build();
    }

    @Bean
    SecurityFilterChain api(HttpSecurity http, ObjectMapper mapper,
                            java.util.Optional<LocalLoginConfig> localLogin) throws Exception {
        localLogin.ifPresent(login -> login.configure(http));
        return http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/health", "/api/v1/health-checks").permitAll()
                .requestMatchers("/api/health", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(server -> server.jwt(withDefaults())
                .authenticationEntryPoint((request, response, ex) -> {
                    new BearerTokenAuthenticationEntryPoint().commence(request, response, ex);
                    writeError(mapper, response, CommonErrorCode.UNAUTHORIZED);
                })
                .accessDeniedHandler((request, response, ex) -> {
                    new BearerTokenAccessDeniedHandler().handle(request, response, ex);
                    writeError(mapper, response, CommonErrorCode.FORBIDDEN);
                })).build();
    }

    private void writeError(ObjectMapper mapper, HttpServletResponse response, CommonErrorCode status)
            throws IOException {
        response.setContentType("application/json");
        mapper.writeValue(response.getOutputStream(), ApiResponse.onFailure(status));
    }
}
