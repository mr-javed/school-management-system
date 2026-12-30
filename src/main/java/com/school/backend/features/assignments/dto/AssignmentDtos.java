package com.school.backend.features.assignments.dto;

import com.school.backend.features.assignments.entity.Assignment;
import com.school.backend.features.assignments.entity.AssignmentSubmission;
import com.school.backend.features.assignments.entity.SubmissionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class AssignmentDtos {

    @Data
    public static class Request {
        @NotBlank private String title;
        private String description;
        private Long classId;
        private Long sectionId;
        private Long subjectId;
        private Long teacherId;
        private LocalDate dueDate;
        private Integer maxMarks;
        private String attachmentUrl;
        private Boolean active;
    }

    @Data
    public static class SubmitRequest {
        @NotNull private Long studentId;
        private String studentName;
        private String content;
        private String submissionUrl;
    }

    @Data
    public static class GradeRequest {
        @NotNull private Double marksObtained;
        private String feedback;
        private SubmissionStatus status;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String title;
        private String description;
        private Long classId;
        private Long sectionId;
        private Long subjectId;
        private Long teacherId;
        private LocalDate dueDate;
        private Integer maxMarks;
        private String attachmentUrl;
        private boolean active;
        private Instant createdAt;

        public static Response from(Assignment a) {
            return Response.builder()
                    .id(a.getId())
                    .title(a.getTitle())
                    .description(a.getDescription())
                    .classId(a.getClassId())
                    .sectionId(a.getSectionId())
                    .subjectId(a.getSubjectId())
                    .teacherId(a.getTeacherId())
                    .dueDate(a.getDueDate())
                    .maxMarks(a.getMaxMarks())
                    .attachmentUrl(a.getAttachmentUrl())
                    .active(a.isActive())
                    .createdAt(a.getCreatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    public static class SubmissionView {
        private Long id;
        private Long assignmentId;
        private String assignmentTitle;
        private Long studentId;
        private String studentName;
        private String content;
        private String submissionUrl;
        private Instant submittedAt;
        private SubmissionStatus status;
        private Double marksObtained;
        private String feedback;

        public static SubmissionView from(AssignmentSubmission s) {
            return SubmissionView.builder()
                    .id(s.getId())
                    .assignmentId(s.getAssignment().getId())
                    .assignmentTitle(s.getAssignment().getTitle())
                    .studentId(s.getStudentId())
                    .studentName(s.getStudentName())
                    .content(s.getContent())
                    .submissionUrl(s.getSubmissionUrl())
                    .submittedAt(s.getSubmittedAt())
                    .status(s.getStatus())
                    .marksObtained(s.getMarksObtained())
                    .feedback(s.getFeedback())
                    .build();
        }
    }
}