package com.school.backend.features.hostel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class HostelDtos {

    @Data
    public static class BuildingRequest {
        @NotBlank private String name;
        @NotBlank private String code;
        private String genderType;
        private String wardenName;
        private String wardenPhone;
        private String address;
        private Boolean active;
    }

    @Data
    public static class RoomRequest {
        @NotNull private Long buildingId;
        @NotBlank private String roomNumber;
        private Integer floorNumber;
        private Integer capacity;
        private String roomType;
        private BigDecimal monthlyFee;
        private Boolean available;
    }

    @Data
    public static class AllocateRequest {
        @NotNull private Long studentId;
        private String studentName;
        @NotNull private Long buildingId;
        @NotNull private Long roomId;
        private LocalDate checkInDate;
    }

    @Data
    @Builder
    public static class Request {
        private BuildingRequest building;
        private RoomRequest room;
        private AllocateRequest allocation;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String message;
    }
}