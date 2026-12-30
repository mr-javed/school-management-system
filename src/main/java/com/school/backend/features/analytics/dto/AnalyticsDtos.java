package com.school.backend.features.analytics.dto;

import java.math.BigDecimal;
import java.util.Map;
import lombok.Builder;
import lombok.Data;

public class AnalyticsDtos {

    @Data
    @Builder
    public static class Request {
        private String range;
    }

    @Data
    @Builder
    public static class Response {
        private long totalStudents;
        private long activeStudents;
        private long totalStaff;
        private long totalClasses;
        private long totalSubjects;
        private long openEnquiries;
        private long pendingApplications;
        private BigDecimal totalFeeBilled;
        private BigDecimal totalFeeCollected;
        private BigDecimal pendingFeeBalance;
        private Map<String, Long> attendanceSummary;
    }
}