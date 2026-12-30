package com.school.backend.features.school_profile.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class SchoolProfileDto {

    @Data
    public static class Request {
        @NotBlank private String name;
        private String tagline;
        private String affiliationCode;
        private String boardName;
        private String establishedYear;
        private String email;
        private String phone;
        private String website;
        private String address;
        private String city;
        private String state;
        private String country;
        private String postalCode;
        private String logoUrl;
        private String darkLogoUrl;
        private String aboutText;
    }

    @Data
    public static class BranchRequest {
        @NotBlank private String name;
        @NotBlank private String code;
        private String address;
        private String city;
        private String state;
        private String phone;
        private String email;
        private String principalName;
        private Boolean mainBranch;
        private Boolean active;
    }
}