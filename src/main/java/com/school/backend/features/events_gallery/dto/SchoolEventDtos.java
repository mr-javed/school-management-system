package com.school.backend.features.events_gallery.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Data;

public class SchoolEventDtos {

    @Data
    public static class Request {
        @NotBlank private String title;
        private String slug;
        private String category;
        private String description;
        private String venue;
        private LocalDate eventDate;
        private String coverImageUrl;
        private Boolean published;
        private List<String> galleryUrls;
    }

    @Data
    public static class GalleryItemRequest {
        @NotBlank private String mediaUrl;
        private String caption;
        private String mediaType;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String title;
        private String slug;
        private String category;
        private String description;
        private String venue;
        private LocalDate eventDate;
        private String coverImageUrl;
        private boolean published;
    }
}