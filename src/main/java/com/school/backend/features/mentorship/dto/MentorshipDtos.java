package com.school.backend.features.mentorship.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class MentorshipDtos {

    @Data
    public static class GroupRequest {
        @NotBlank private String name;
        @NotNull private Long mentorId;
        private String mentorName;
        private Long academicYearId;
        private String description;
        private Boolean active;
    }

    @Data
    public static class AllocateRequest {
        @NotNull private Long mentorGroupId;
        @NotNull private Long studentId;
        private String studentName;
        private String classLabel;
    }

    @Data
    public static class MeetingLogRequest {
        @NotNull private Long mentorGroupId;
        private Long mentorId;
        private LocalDate meetingDate;
        @NotBlank private String topic;
        private String notes;
        private String actionItems;
        private Boolean parentContacted;
    }

    @Data
    public static class RemarkRequest {
        @NotNull private Long studentId;
        @NotNull private Long mentorId;
        private String category;
        @NotBlank private String remark;
        private Boolean sharedWithParent;
    }

    @Data
    @Builder
    public static class Request {
        private GroupRequest group;
        private AllocateRequest allocation;
        private MeetingLogRequest meetingLog;
        private RemarkRequest remark;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String message;
    }
}