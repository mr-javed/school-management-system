package com.school.backend.features.analytics.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.analytics.dto.AnalyticsDtos.Response;
import com.school.backend.features.analytics.service.DashboardAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardSummaryController {

    private final DashboardAnalyticsService dashboardAnalyticsService;

    public record DashboardSummary(Response overview) {}

    @GetMapping("/summary")
    public ApiResponse<DashboardSummary> summary() {
        return ApiResponse.ok(new DashboardSummary(dashboardAnalyticsService.getOverview()));
    }
}