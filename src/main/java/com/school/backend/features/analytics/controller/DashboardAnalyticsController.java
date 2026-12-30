package com.school.backend.features.analytics.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.analytics.dto.AnalyticsDtos.Response;
import com.school.backend.features.analytics.service.DashboardAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class DashboardAnalyticsController {

    private final DashboardAnalyticsService dashboardAnalyticsService;

    @GetMapping("/overview")
    public ApiResponse<Response> overview() {
        return ApiResponse.ok(dashboardAnalyticsService.getOverview());
    }
}