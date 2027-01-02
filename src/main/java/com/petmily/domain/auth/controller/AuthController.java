package com.petmily.domain.auth.controller;

import com.petmily.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AuthController {
    @SecurityRequirement(name = "bearer")
    @GetMapping({"/api/auth/check", "/api/v1/auth-checks"})
    ApiResponse<Void> check() {
        return ApiResponse.onSuccess(null);
    }
}
