package com.school.backend.features.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class LibraryDtos {

    @Data
    public static class BookRequest {
        @NotBlank private String title;
        @NotBlank private String author;
        private String isbn;
        private String publisher;
        private String category;
        private String rackNumber;
        private Integer totalCopies;
    }

    @Data
    public static class IssueRequest {
        @NotNull private Long bookId;
        @NotBlank private String borrowerType;
        @NotNull private Long borrowerId;
        private String borrowerName;
        private LocalDate dueDate;
    }

    @Data
    public static class ReturnRequest {
        private BigDecimal fineAmount;
    }

    @Data
    @Builder
    public static class Request {
        private BookRequest book;
        private IssueRequest issue;
        private ReturnRequest returnRequest;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String message;
    }
}