package com.school.backend.features.staff.dto;

import com.school.backend.features.staff.entity.StaffCategory;
import com.school.backend.features.staff.entity.StaffCertification;
import com.school.backend.features.staff.entity.StaffEducation;
import com.school.backend.features.staff.entity.StaffExperience;
import com.school.backend.features.staff.entity.StaffProfile;
import com.school.backend.features.staff.entity.StaffStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class StaffDtos {

    @Data
    public static class Request {
        private String employeeCode;
        @NotBlank private String fullName;
        @NotBlank @Email private String email;
        private String phone;
        private LocalDate dateOfBirth;
        private String gender;
        private StaffCategory category;
        private String designation;
        private Long departmentId;
        private Long userId;
        private LocalDate joiningDate;
        private String qualification;
        private Integer experienceYears;
        private String address;
        private String city;
        private String state;
        private String photoUrl;
        private String bio;
        private StaffStatus status;
        private Boolean featuredOnPublicSite;
    }

    @Data
    public static class EducationRequest {
        @NotBlank private String degree;
        @NotBlank private String institution;
        private String specialization;
        private Integer completionYear;
        private String gradeOrScore;
    }

    @Data
    public static class ExperienceRequest {
        @NotBlank private String organization;
        @NotBlank private String roleTitle;
        private LocalDate startDate;
        private LocalDate endDate;
        private String summary;
    }

    @Data
    public static class CertificationRequest {
        @NotBlank private String title;
        @NotBlank private String issuer;
        private LocalDate issueDate;
        private LocalDate expiryDate;
        private String credentialUrl;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String employeeCode;
        private String fullName;
        private String email;
        private String phone;
        private LocalDate dateOfBirth;
        private String gender;
        private StaffCategory category;
        private String designation;
        private Long departmentId;
        private Long userId;
        private LocalDate joiningDate;
        private String qualification;
        private Integer experienceYears;
        private String address;
        private String city;
        private String state;
        private String photoUrl;
        private String bio;
        private StaffStatus status;
        private boolean featuredOnPublicSite;

        public static Response from(StaffProfile s) {
            return Response.builder()
                    .id(s.getId())
                    .employeeCode(s.getEmployeeCode())
                    .fullName(s.getFullName())
                    .email(s.getEmail())
                    .phone(s.getPhone())
                    .dateOfBirth(s.getDateOfBirth())
                    .gender(s.getGender())
                    .category(s.getCategory())
                    .designation(s.getDesignation())
                    .departmentId(s.getDepartmentId())
                    .userId(s.getUserId())
                    .joiningDate(s.getJoiningDate())
                    .qualification(s.getQualification())
                    .experienceYears(s.getExperienceYears())
                    .address(s.getAddress())
                    .city(s.getCity())
                    .state(s.getState())
                    .photoUrl(s.getPhotoUrl())
                    .bio(s.getBio())
                    .status(s.getStatus())
                    .featuredOnPublicSite(s.isFeaturedOnPublicSite())
                    .build();
        }
    }

    @Data
    @Builder
    public static class EducationView {
        private Long id;
        private Long staffId;
        private String degree;
        private String institution;
        private String specialization;
        private Integer completionYear;
        private String gradeOrScore;

        public static EducationView from(StaffEducation e) {
            return EducationView.builder()
                    .id(e.getId())
                    .staffId(e.getStaff().getId())
                    .degree(e.getDegree())
                    .institution(e.getInstitution())
                    .specialization(e.getSpecialization())
                    .completionYear(e.getCompletionYear())
                    .gradeOrScore(e.getGradeOrScore())
                    .build();
        }
    }

    @Data
    @Builder
    public static class ExperienceView {
        private Long id;
        private Long staffId;
        private String organization;
        private String roleTitle;
        private LocalDate startDate;
        private LocalDate endDate;
        private String summary;

        public static ExperienceView from(StaffExperience e) {
            return ExperienceView.builder()
                    .id(e.getId())
                    .staffId(e.getStaff().getId())
                    .organization(e.getOrganization())
                    .roleTitle(e.getRoleTitle())
                    .startDate(e.getStartDate())
                    .endDate(e.getEndDate())
                    .summary(e.getSummary())
                    .build();
        }
    }

    @Data
    @Builder
    public static class CertificationView {
        private Long id;
        private Long staffId;
        private String title;
        private String issuer;
        private LocalDate issueDate;
        private LocalDate expiryDate;
        private String credentialUrl;

        public static CertificationView from(StaffCertification c) {
            return CertificationView.builder()
                    .id(c.getId())
                    .staffId(c.getStaff().getId())
                    .title(c.getTitle())
                    .issuer(c.getIssuer())
                    .issueDate(c.getIssueDate())
                    .expiryDate(c.getExpiryDate())
                    .credentialUrl(c.getCredentialUrl())
                    .build();
        }
    }
}