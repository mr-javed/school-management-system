package com.school.backend.features.facilities.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Data;

public class FacilityDto {

    @Data
    public static class Request {
        @NotBlank private String name;
        private String slug;
        private String category;
        private String location;
        private Integer capacity;
        private String description;
        private String coverImageUrl;
        private Boolean active;
        private List<String> features;
        private List<String> imageUrls;
    }
}