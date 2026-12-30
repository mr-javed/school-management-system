package com.school.backend.features.departments.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class DepartmentDto {

    @Data
    public static class Request {
        @NotBlank private String name;
        @NotBlank private String code;
        private String description;
        private String headOfDepartment;
        private String contactEmail;
        private String contactPhone;
        private Boolean active;
    }
}