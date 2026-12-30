package com.school.backend.features.admissions.dto;

import com.school.backend.features.admissions.entity.AdmissionApplication;
import com.school.backend.features.admissions.entity.AdmissionEnquiry;
import com.school.backend.features.admissions.entity.AdmissionStatus;
import com.school.backend.features.admissions.entity.EnquiryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class AdmissionDtos {

    @Data
    public static class EnquiryRequest {
        @NotBlank private String studentName;
        @NotBlank private String parentName;
        @NotBlank private String phone;
        private String email;
        private Long targetClassId;
        private String targetClassName;
        private String source;
        private String notes;
        private EnquiryStatus status;
    }

    @Data
    public static class ApplicationRequest {
        @NotBlank private String studentName;
        private LocalDate dateOfBirth;
        private String gender;
        private String previousSchool;
        private Long targetClassId;
        private String targetClassName;
        private Long academicYearId;
        @NotBlank private String parentName;
        @NotBlank private String phone;
        private String email;
        private String address;
        private String remarks;
    }

    @Data
    public static class ReviewRequest {
        @NotNull private AdmissionStatus status;
        private String reviewNotes;
    }

    @Data
    @Builder
    public static class EnquiryResponse {
        private Long id;
        private String studentName;
        private String parentName;
        private String phone;
        private String email;
        private Long targetClassId;
        private String targetClassName;
        private String source;
        private String notes;
        private EnquiryStatus status;
        private Instant createdAt;

        public static EnquiryResponse from(AdmissionEnquiry e) {
            return EnquiryResponse.builder()
                    .id(e.getId())
                    .studentName(e.getStudentName())
                    .parentName(e.getParentName())
                    .phone(e.getPhone())
                    .email(e.getEmail())
                    .targetClassId(e.getTargetClassId())
                    .targetClassName(e.getTargetClassName())
                    .source(e.getSource())
                    .notes(e.getNotes())
                    .status(e.getStatus())
                    .createdAt(e.getCreatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    public static class ApplicationResponse {
        private Long id;
        private String applicationNumber;
        private String studentName;
        private LocalDate dateOfBirth;
        private String gender;
        private String previousSchool;
        private Long targetClassId;
        private String targetClassName;
        private Long academicYearId;
        private String parentName;
        private String phone;
        private String email;
        private String address;
        private String remarks;
        private String reviewNotes;
        private AdmissionStatus status;
        private Instant createdAt;

        public static ApplicationResponse from(AdmissionApplication a) {
            return ApplicationResponse.builder()
                    .id(a.getId())
                    .applicationNumber(a.getApplicationNumber())
                    .studentName(a.getStudentName())
                    .dateOfBirth(a.getDateOfBirth())
                    .gender(a.getGender())
                    .previousSchool(a.getPreviousSchool())
                    .targetClassId(a.getTargetClassId())
                    .targetClassName(a.getTargetClassName())
                    .academicYearId(a.getAcademicYearId())
                    .parentName(a.getParentName())
                    .phone(a.getPhone())
                    .email(a.getEmail())
                    .address(a.getAddress())
                    .remarks(a.getRemarks())
                    .reviewNotes(a.getReviewNotes())
                    .status(a.getStatus())
                    .createdAt(a.getCreatedAt())
                    .build();
        }
    }
}