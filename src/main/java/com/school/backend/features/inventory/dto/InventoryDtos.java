package com.school.backend.features.inventory.dto;

import com.school.backend.features.inventory.entity.AssetStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

public class InventoryDtos {

    @Data
    public static class AssetRequest {
        private String assetTag;
        @NotBlank private String name;
        private String category;
        private String location;
        private Integer totalQuantity;
        private BigDecimal unitValue;
        private AssetStatus status;
    }

    @Data
    public static class AllocateRequest {
        @NotNull private Long assetId;
        @NotBlank private String assigneeType;
        @NotNull private Long assigneeId;
        private String assigneeName;
        private Integer quantity;
    }

    @Data
    @Builder
    public static class Request {
        private AssetRequest asset;
        private AllocateRequest allocation;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String message;
    }
}