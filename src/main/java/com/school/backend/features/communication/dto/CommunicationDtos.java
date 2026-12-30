package com.school.backend.features.communication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class CommunicationDtos {

    @Data
    public static class SendMessageRequest {
        private Long studentId;
        @NotNull private Long recipientUserId;
        private String recipientName;
        private String recipientRole;
        private String subject;
        @NotBlank private String body;
        private String attachmentUrl;
    }
}