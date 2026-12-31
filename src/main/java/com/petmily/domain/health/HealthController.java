package com.petmily.domain.health;

import com.petmily.global.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class HealthController {
    record Health(String status) {}

    @GetMapping("/health")
    ApiResponse<Health> health() {
        return ApiResponse.ok(legacyHealth());
    }

    @GetMapping("/api/health")
    Health legacyHealth() {
        return new Health("UP");
    }
}
