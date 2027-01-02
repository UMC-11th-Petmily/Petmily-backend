package com.petmily.domain.health.controller;

import com.petmily.domain.health.dto.HealthResponse;
import com.petmily.global.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class HealthController {
    @GetMapping({"/health", "/api/health", "/api/v1/health-checks"})
    ApiResponse<HealthResponse> health() {
        return ApiResponse.onSuccess(new HealthResponse("UP"));
    }
}
