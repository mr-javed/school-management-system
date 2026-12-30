package com.school.backend.features.transport.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalTime;
import lombok.Builder;
import lombok.Data;

public class TransportDtos {

    @Data
    public static class VehicleRequest {
        @NotBlank private String vehicleNumber;
        private String model;
        private Integer capacity;
        private String driverName;
        private String driverPhone;
        private String conductorName;
        private Boolean active;
    }

    @Data
    public static class RouteRequest {
        @NotBlank private String name;
        @NotBlank private String code;
        private Long vehicleId;
        private String startPoint;
        private String endPoint;
        private BigDecimal monthlyFee;
        private Boolean active;
    }

    @Data
    public static class StopRequest {
        @NotBlank private String stopName;
        private Integer stopOrder;
        private LocalTime pickupTime;
        private LocalTime dropTime;
        private BigDecimal stopFee;
    }

    @Data
    public static class AllocationRequest {
        @NotNull private Long studentId;
        private String studentName;
        @NotNull private Long routeId;
        private Long stopId;
        private String stopName;
        private Boolean active;
    }

    @Data
    @Builder
    public static class Request {
        private VehicleRequest vehicle;
        private RouteRequest route;
        private StopRequest stop;
        private AllocationRequest allocation;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String message;
    }
}