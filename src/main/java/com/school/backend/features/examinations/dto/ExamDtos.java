package com.school.backend.features.examinations.dto;

import com.school.backend.features.examinations.entity.ExamStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.Builder;
import lombok.Data;

public class ExamDtos {

    @Data
    public static class ExamRequest {
        @NotBlank private String name;
        private String examType;
        private Long academicYearId;
        private Long classId;
        private LocalDate startDate;
        private LocalDate endDate;
        private ExamStatus status;
        private Boolean approved;
    }

    @Data
    public static class ScheduleRequest {
        @NotNull private Long subjectId;
        private String subjectName;
        @NotNull private LocalDate examDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private String roomNumber;
        private Double maxMarks;
        private Double passMarks;
    }

    @Data
    public static class MarkEntryItem {
        @NotNull private Long studentId;
        @NotNull private Long subjectId;
        private Double theoryMarks;
        private Double practicalMarks;
        private Double maxTheoryMarks;
        private Double maxPracticalMarks;
        @NotNull private Double marksObtained;
        private Double maxMarks;
        private String remarks;
        private Boolean absent;
    }

    @Data
    public static class BulkMarksRequest {
        @NotNull private Long examId;
        @NotNull private List<MarkEntryItem> marks;
    }

    @Data
    public static class GradeScaleRequest {
        @NotBlank private String grade;
        @NotNull private Double minPercentage;
        @NotNull private Double maxPercentage;
        private Double gradePoints;
        private String remark;
    }

    @Data
    @Builder
    public static class Request {
        private ExamRequest exam;
        private ScheduleRequest schedule;
        private BulkMarksRequest bulkMarks;
        private GradeScaleRequest gradeScale;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String message;
    }
}