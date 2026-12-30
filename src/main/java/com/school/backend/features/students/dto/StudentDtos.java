package com.school.backend.features.students.dto;

import com.school.backend.features.students.entity.ParentGuardian;
import com.school.backend.features.students.entity.StudentDisciplineLog;
import com.school.backend.features.students.entity.StudentDocument;
import com.school.backend.features.students.entity.StudentEnrollment;
import com.school.backend.features.students.entity.StudentProfile;
import com.school.backend.features.students.entity.StudentStatus;
import com.school.backend.features.students.entity.TransferCertificate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class StudentDtos {

    @Data
    public static class Request {
        private String admissionNumber;
        @NotBlank private String fullName;
        private String email;
        private String phone;
        private LocalDate dateOfBirth;
        private String gender;
        private String bloodGroup;
        private String nationality;
        private String category;
        private String address;
        private String city;
        private String state;
        private String postalCode;
        private String photoUrl;
        private Long userId;
        private Long currentClassId;
        private Long currentSectionId;
        private Long academicYearId;
        private StudentStatus status;
        private String medicalNotes;
        private String coCurricularActivities;
    }

    @Data
    public static class GuardianRequest {
        private Long userId;
        @NotBlank private String fullName;
        @NotBlank private String relation;
        @NotBlank private String phone;
        private String email;
        private String occupation;
        private String address;
        private Boolean primaryContact;
    }

    @Data
    public static class DisciplineRequest {
        private LocalDate incidentDate;
        @NotBlank private String incidentType;
        private String severity;
        @NotBlank private String description;
        private String actionTaken;
        private String reportedBy;
        private Boolean resolved;
    }

    @Data
    public static class DocumentRequest {
        @NotBlank private String documentType;
        @NotBlank private String title;
        @NotBlank private String fileUrl;
        private Boolean verified;
    }

    @Data
    public static class TcRequest {
        private String tcNumber;
        private LocalDate issueDate;
        @NotBlank private String reason;
        private String conduct;
        private String remarks;
    }

    @Data
    public static class EnrollmentRequest {
        @NotNull private Long academicYearId;
        @NotNull private Long classId;
        private Long sectionId;
        private String rollNumber;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String admissionNumber;
        private String fullName;
        private String email;
        private String phone;
        private LocalDate dateOfBirth;
        private String gender;
        private String bloodGroup;
        private String nationality;
        private String category;
        private String address;
        private String city;
        private String state;
        private String postalCode;
        private String photoUrl;
        private Long userId;
        private Long currentClassId;
        private Long currentSectionId;
        private Long academicYearId;
        private StudentStatus status;
        private String medicalNotes;
        private String coCurricularActivities;
        private Instant createdAt;
        private Instant updatedAt;

        public static Response from(StudentProfile s) {
            return Response.builder()
                    .id(s.getId())
                    .admissionNumber(s.getAdmissionNumber())
                    .fullName(s.getFullName())
                    .email(s.getEmail())
                    .phone(s.getPhone())
                    .dateOfBirth(s.getDateOfBirth())
                    .gender(s.getGender())
                    .bloodGroup(s.getBloodGroup())
                    .nationality(s.getNationality())
                    .category(s.getCategory())
                    .address(s.getAddress())
                    .city(s.getCity())
                    .state(s.getState())
                    .postalCode(s.getPostalCode())
                    .photoUrl(s.getPhotoUrl())
                    .userId(s.getUserId())
                    .currentClassId(s.getCurrentClassId())
                    .currentSectionId(s.getCurrentSectionId())
                    .academicYearId(s.getAcademicYearId())
                    .status(s.getStatus())
                    .medicalNotes(s.getMedicalNotes())
                    .coCurricularActivities(s.getCoCurricularActivities())
                    .createdAt(s.getCreatedAt())
                    .updatedAt(s.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    public static class GuardianView {
        private Long id;
        private Long userId;
        private Long studentId;
        private String fullName;
        private String relation;
        private String phone;
        private String email;
        private String occupation;
        private String address;
        private boolean primaryContact;

        public static GuardianView from(ParentGuardian g) {
            return GuardianView.builder()
                    .id(g.getId())
                    .userId(g.getUserId())
                    .studentId(g.getStudent().getId())
                    .fullName(g.getFullName())
                    .relation(g.getRelation())
                    .phone(g.getPhone())
                    .email(g.getEmail())
                    .occupation(g.getOccupation())
                    .address(g.getAddress())
                    .primaryContact(g.isPrimaryContact())
                    .build();
        }
    }

    @Data
    @Builder
    public static class DisciplineView {
        private Long id;
        private Long studentId;
        private String studentName;
        private LocalDate incidentDate;
        private String incidentType;
        private String severity;
        private String description;
        private String actionTaken;
        private String reportedBy;
        private boolean resolved;

        public static DisciplineView from(StudentDisciplineLog d) {
            return DisciplineView.builder()
                    .id(d.getId())
                    .studentId(d.getStudent().getId())
                    .studentName(d.getStudent().getFullName())
                    .incidentDate(d.getIncidentDate())
                    .incidentType(d.getIncidentType())
                    .severity(d.getSeverity())
                    .description(d.getDescription())
                    .actionTaken(d.getActionTaken())
                    .reportedBy(d.getReportedBy())
                    .resolved(d.isResolved())
                    .build();
        }
    }

    @Data
    @Builder
    public static class DocumentView {
        private Long id;
        private Long studentId;
        private String documentType;
        private String title;
        private String fileUrl;
        private boolean verified;

        public static DocumentView from(StudentDocument doc) {
            return DocumentView.builder()
                    .id(doc.getId())
                    .studentId(doc.getStudent().getId())
                    .documentType(doc.getDocumentType())
                    .title(doc.getTitle())
                    .fileUrl(doc.getFileUrl())
                    .verified(doc.isVerified())
                    .build();
        }
    }

    @Data
    @Builder
    public static class TcView {
        private Long id;
        private Long studentId;
        private String studentName;
        private String admissionNumber;
        private String tcNumber;
        private LocalDate issueDate;
        private String reason;
        private String conduct;
        private String remarks;
        private boolean issued;

        public static TcView from(TransferCertificate tc) {
            return TcView.builder()
                    .id(tc.getId())
                    .studentId(tc.getStudent().getId())
                    .studentName(tc.getStudent().getFullName())
                    .admissionNumber(tc.getStudent().getAdmissionNumber())
                    .tcNumber(tc.getTcNumber())
                    .issueDate(tc.getIssueDate())
                    .reason(tc.getReason())
                    .conduct(tc.getConduct())
                    .remarks(tc.getRemarks())
                    .issued(tc.isIssued())
                    .build();
        }
    }

    @Data
    @Builder
    public static class EnrollmentView {
        private Long id;
        private Long studentId;
        private Long academicYearId;
        private Long classId;
        private Long sectionId;
        private String rollNumber;
        private LocalDate enrolledDate;
        private boolean currentEnrollment;

        public static EnrollmentView from(StudentEnrollment e) {
            return EnrollmentView.builder()
                    .id(e.getId())
                    .studentId(e.getStudent().getId())
                    .academicYearId(e.getAcademicYearId())
                    .classId(e.getClassId())
                    .sectionId(e.getSectionId())
                    .rollNumber(e.getRollNumber())
                    .enrolledDate(e.getEnrolledDate())
                    .currentEnrollment(e.isCurrentEnrollment())
                    .build();
        }
    }
}