package com.school.backend.features.class_representatives.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class ClassRepDtos {

    @Data
    public static class AssignCrRequest {
        @NotNull private Long studentId;
        private String studentName;
        private Long userId;
        @NotNull private Long classId;
        private Long sectionId;
        private String classLabel;
    }

    @Data
    public static class DailyReportRequest {
        private Long crId;
        private Long classId;
        private Long sectionId;
        private LocalDate reportDate;
        private Integer presentCount;
        private Integer absentCount;
        @NotBlank private String summary;
        private String pendingTopics;
    }

    @Data
    public static class IssueTicketRequest {
        private Long crId;
        private Long classId;
        private Long sectionId;
        @NotBlank private String title;
        private String category;
        private String priority;
        @NotBlank private String description;
    }

    @Data
    @Builder
    public static class Request {
        private AssignCrRequest assignCr;
        private DailyReportRequest dailyReport;
        private IssueTicketRequest issueTicket;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String message;
    }
}