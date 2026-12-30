package com.school.backend.features.academics.dto;

import com.school.backend.features.academics.entity.AcademicYear;
import com.school.backend.features.academics.entity.ClassSubjectMapping;
import com.school.backend.features.academics.entity.SchoolClass;
import com.school.backend.features.academics.entity.Section;
import com.school.backend.features.academics.entity.Subject;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class AcademicDtos {

    @Data
    public static class AcademicYearRequest {
        @NotBlank private String name;
        @NotNull private LocalDate startDate;
        @NotNull private LocalDate endDate;
        private Boolean currentYear;
        private Boolean active;
    }

    @Data
    public static class ClassRequest {
        @NotBlank private String name;
        @NotBlank private String code;
        private Integer displayOrder;
        private String stream;
        private String description;
        private Boolean active;
    }

    @Data
    public static class SectionRequest {
        @NotNull private Long classId;
        @NotBlank private String name;
        private Integer capacity;
        private String roomNumber;
        private Long classTeacherId;
        private Boolean active;
    }

    @Data
    public static class SubjectRequest {
        @NotBlank private String name;
        @NotBlank private String code;
        private String subjectType;
        private Integer maxMarks;
        private Integer passMarks;
        private String description;
        private Boolean active;
    }

    @Data
    public static class SubjectMappingRequest {
        @NotNull private Long classId;
        private Long sectionId;
        @NotNull private Long subjectId;
        private Long academicYearId;
        private Long teacherId;
        private Integer weeklyPeriods;
    }

    @Data
    @Builder
    public static class SectionView {
        private Long id;
        private Long classId;
        private String className;
        private String name;
        private Integer capacity;
        private String roomNumber;
        private Long classTeacherId;
        private boolean active;

        public static SectionView from(Section s) {
            return SectionView.builder()
                    .id(s.getId())
                    .classId(s.getSchoolClass().getId())
                    .className(s.getSchoolClass().getName())
                    .name(s.getName())
                    .capacity(s.getCapacity())
                    .roomNumber(s.getRoomNumber())
                    .classTeacherId(s.getClassTeacherId())
                    .active(s.isActive())
                    .build();
        }
    }

    @Data
    @Builder
    public static class SubjectMappingView {
        private Long id;
        private Long classId;
        private String className;
        private Long sectionId;
        private String sectionName;
        private Long subjectId;
        private String subjectName;
        private String subjectCode;
        private Long academicYearId;
        private String academicYearName;
        private Long teacherId;
        private Integer weeklyPeriods;

        public static SubjectMappingView from(ClassSubjectMapping m) {
            return SubjectMappingView.builder()
                    .id(m.getId())
                    .classId(m.getSchoolClass().getId())
                    .className(m.getSchoolClass().getName())
                    .sectionId(m.getSection() != null ? m.getSection().getId() : null)
                    .sectionName(m.getSection() != null ? m.getSection().getName() : null)
                    .subjectId(m.getSubject().getId())
                    .subjectName(m.getSubject().getName())
                    .subjectCode(m.getSubject().getCode())
                    .academicYearId(m.getAcademicYear() != null ? m.getAcademicYear().getId() : null)
                    .academicYearName(
                            m.getAcademicYear() != null ? m.getAcademicYear().getName() : null)
                    .teacherId(m.getTeacherId())
                    .weeklyPeriods(m.getWeeklyPeriods())
                    .build();
        }
    }

    @Data
    @Builder
    public static class Response {
        private AcademicYear academicYear;
        private SchoolClass schoolClass;
        private SectionView section;
        private Subject subject;
        private SubjectMappingView mapping;
    }

    @Data
    public static class Request {
        private AcademicYearRequest academicYear;
        private ClassRequest schoolClass;
        private SectionRequest section;
        private SubjectRequest subject;
        private SubjectMappingRequest mapping;
    }
}