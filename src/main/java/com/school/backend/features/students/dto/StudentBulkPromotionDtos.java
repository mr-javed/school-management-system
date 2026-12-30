package com.school.backend.features.students.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

public class StudentBulkPromotionDtos {

    @Data
    public static class BulkPromotionRequest {
        @NotEmpty private List<Long> studentIds;
        @NotNull private Long targetAcademicYearId;
        @NotNull private Long targetClassId;
        private Long targetSectionId;
    }

    @Data
    public static class SectionTransferRequest {
        @NotNull private Long targetSectionId;
        private String newRollNumber;
    }
}