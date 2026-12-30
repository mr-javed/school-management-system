package com.school.backend.features.notices.dto;

import com.school.backend.features.notices.entity.NoticeAudience;
import com.school.backend.features.notices.entity.NoticePriority;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class NoticeDto {

    @Data
    public static class Request {
        @NotBlank private String title;
        private String slug;
        @NotBlank private String contentMarkdown;
        private NoticeAudience audience;
        private NoticePriority priority;
        private String attachmentUrl;
        private LocalDate publishDate;
        private LocalDate expiryDate;
        private Boolean published;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String title;
        private String slug;
        private String contentMarkdown;
        private NoticeAudience audience;
        private NoticePriority priority;
        private String attachmentUrl;
        private LocalDate publishDate;
        private LocalDate expiryDate;
        private boolean published;
    }
}