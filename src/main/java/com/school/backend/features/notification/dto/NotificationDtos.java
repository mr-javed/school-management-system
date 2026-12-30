package com.school.backend.features.notification.dto;

import com.school.backend.features.notification.entity.NotificationChannel;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class NotificationDtos {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SendRequest {
        @NotBlank private String recipientEmail;
        private Long recipientUserId;
        @NotBlank private String title;
        @NotBlank private String message;
        private NotificationChannel channel;
        private String actionUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String recipientEmail;
        private Long recipientUserId;
        private String title;
        private String message;
        private NotificationChannel channel;
        private String actionUrl;
        private boolean readFlag;
    }
}