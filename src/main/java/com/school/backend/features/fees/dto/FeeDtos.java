package com.school.backend.features.fees.dto;

import com.school.backend.features.fees.entity.PaymentMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class FeeDtos {

    @Data
    public static class StructureRequest {
        @NotBlank private String title;
        private Long academicYearId;
        private Long classId;
        private Long categoryId;
        private String categoryName;
        private String frequency;
        @NotNull private BigDecimal amount;
        private LocalDate dueDate;
        private Boolean active;
    }

    @Data
    public static class InvoiceCreateRequest {
        @NotNull private Long studentId;
        private String studentName;
        private Long feeStructureId;
        private String feeTitle;
        @NotNull private BigDecimal totalAmount;
        private BigDecimal discountAmount;
        private LocalDate dueDate;
    }

    @Data
    public static class CollectPaymentRequest {
        @NotNull private Long invoiceId;
        @NotNull private BigDecimal amountPaid;
        private PaymentMode paymentMode;
        private String transactionReference;
        private String remarks;
    }

    @Data
    @Builder
    public static class Request {
        private StructureRequest structure;
        private InvoiceCreateRequest invoice;
        private CollectPaymentRequest payment;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String referenceNumber;
        private String message;
    }
}