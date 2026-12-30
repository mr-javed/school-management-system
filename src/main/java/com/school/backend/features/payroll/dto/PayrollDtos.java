package com.school.backend.features.payroll.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

public class PayrollDtos {

    @Data
    public static class StructureRequest {
        @NotNull private Long staffId;
        @NotNull private BigDecimal basicSalary;
        private BigDecimal hra;
        private BigDecimal allowances;
        private BigDecimal deductions;
        private Boolean active;
    }

    @Data
    public static class GenerateRequest {
        @NotNull private Long staffId;
        private String staffName;
        @NotNull @Min(1) @Max(12) private Integer payMonth;
        @NotNull @Min(2000) private Integer payYear;
        private BigDecimal extraDeductions;
    }

    @Data
    @Builder
    public static class Request {
        private StructureRequest structure;
        private GenerateRequest generate;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String message;
    }
}