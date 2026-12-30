package com.school.backend.features.careers.dto;

import com.school.backend.features.careers.entity.ApplicationStatus;
import com.school.backend.features.careers.entity.EmploymentType;
import com.school.backend.features.careers.entity.JobApplication;
import com.school.backend.features.careers.entity.JobOpening;
import com.school.backend.features.careers.entity.JobOpeningStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class JobDto {

    @Data
    public static class Request {
        @NotBlank private String title;
        private String department;
        private String location;
        private EmploymentType employmentType;
        private String experienceRequired;
        private String salaryRange;
        private String description;
        private String requirements;
        private LocalDate closingDate;
        private JobOpeningStatus status;
    }

    @Data
    public static class ApplyRequest {
        @NotBlank private String applicantName;
        @NotBlank @Email private String email;
        @NotBlank private String phone;
        private String qualification;
        private Integer experienceYears;
        private String resumeUrl;
        private String coverLetter;
    }

    @Data
    public static class ApplicationStatusRequest {
        @NotNull private ApplicationStatus status;
        private String reviewNotes;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String title;
        private String department;
        private String location;
        private EmploymentType employmentType;
        private String experienceRequired;
        private String salaryRange;
        private String description;
        private String requirements;
        private LocalDate closingDate;
        private JobOpeningStatus status;
        private Instant createdAt;

        public static Response from(JobOpening j) {
            return Response.builder()
                    .id(j.getId())
                    .title(j.getTitle())
                    .department(j.getDepartment())
                    .location(j.getLocation())
                    .employmentType(j.getEmploymentType())
                    .experienceRequired(j.getExperienceRequired())
                    .salaryRange(j.getSalaryRange())
                    .description(j.getDescription())
                    .requirements(j.getRequirements())
                    .closingDate(j.getClosingDate())
                    .status(j.getStatus())
                    .createdAt(j.getCreatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    public static class ApplicationView {
        private Long id;
        private Long jobId;
        private String jobTitle;
        private String applicantName;
        private String email;
        private String phone;
        private String qualification;
        private Integer experienceYears;
        private String resumeUrl;
        private String coverLetter;
        private String reviewNotes;
        private ApplicationStatus status;
        private Instant createdAt;

        public static ApplicationView from(JobApplication a) {
            return ApplicationView.builder()
                    .id(a.getId())
                    .jobId(a.getJobOpening().getId())
                    .jobTitle(a.getJobOpening().getTitle())
                    .applicantName(a.getApplicantName())
                    .email(a.getEmail())
                    .phone(a.getPhone())
                    .qualification(a.getQualification())
                    .experienceYears(a.getExperienceYears())
                    .resumeUrl(a.getResumeUrl())
                    .coverLetter(a.getCoverLetter())
                    .reviewNotes(a.getReviewNotes())
                    .status(a.getStatus())
                    .createdAt(a.getCreatedAt())
                    .build();
        }
    }
}