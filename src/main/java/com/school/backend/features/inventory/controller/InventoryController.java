package com.school.backend.features.inventory.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.inventory.dto.InventoryDtos.AllocateRequest;
import com.school.backend.features.inventory.dto.InventoryDtos.AssetRequest;
import com.school.backend.features.inventory.entity.AssetAllocation;
import com.school.backend.features.inventory.entity.AssetItem;
import com.school.backend.features.inventory.service.InventoryService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/assets")
    public ApiResponse<List<AssetItem>> listAssets() {
        return ApiResponse.ok(inventoryService.listAssets());
    }

    @PostMapping("/assets")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AssetItem> createAsset(@Valid @RequestBody AssetRequest request) {
        return ApiResponse.ok("Asset created", inventoryService.createAsset(request));
    }

    @GetMapping("/allocations")
    public ApiResponse<List<AssetAllocation>> listAllocations() {
        return ApiResponse.ok(inventoryService.listAllocations());
    }

    @PostMapping("/allocations")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AssetAllocation> allocate(@Valid @RequestBody AllocateRequest request) {
        return ApiResponse.ok("Asset allocated", inventoryService.allocate(request));
    }
}