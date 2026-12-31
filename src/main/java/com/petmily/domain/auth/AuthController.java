package com.petmily.domain.auth;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AuthController {
    @SecurityRequirement(name = "bearer")
    @GetMapping("/api/auth/check")
    void check() {}
}
