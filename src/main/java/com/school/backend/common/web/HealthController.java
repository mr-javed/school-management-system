package com.school.backend.common.web;

import com.school.backend.common.dto.ApiResponse;
import java.time.Instant;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @GetMapping
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.ok(
                "Service healthy",
                Map.of(
                        "status", "UP",
                        "service", "school-management-backend",
                        "timestamp", Instant.now().toString()));
    }
}
