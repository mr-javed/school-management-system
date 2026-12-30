package com.school.backend.features.hostel.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.hostel.dto.HostelDtos.AllocateRequest;
import com.school.backend.features.hostel.dto.HostelDtos.BuildingRequest;
import com.school.backend.features.hostel.dto.HostelDtos.RoomRequest;
import com.school.backend.features.hostel.entity.HostelAllocation;
import com.school.backend.features.hostel.entity.HostelBuilding;
import com.school.backend.features.hostel.entity.HostelRoom;
import com.school.backend.features.hostel.service.HostelService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/hostel")
@RequiredArgsConstructor
public class HostelController {

    private final HostelService hostelService;

    @GetMapping("/buildings")
    public ApiResponse<List<HostelBuilding>> listBuildings() {
        return ApiResponse.ok(hostelService.listBuildings());
    }

    @PostMapping("/buildings")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<HostelBuilding> createBuilding(
            @Valid @RequestBody BuildingRequest request) {
        return ApiResponse.ok("Building created", hostelService.createBuilding(request));
    }

    @GetMapping("/rooms")
    public ApiResponse<List<HostelRoom>> listRooms(
            @RequestParam(required = false) Long buildingId) {
        return ApiResponse.ok(hostelService.listRooms(buildingId));
    }

    @PostMapping("/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<HostelRoom> createRoom(@Valid @RequestBody RoomRequest request) {
        return ApiResponse.ok("Room created", hostelService.createRoom(request));
    }

    @GetMapping("/allocations")
    public ApiResponse<List<HostelAllocation>> listAllocations(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return ApiResponse.ok(hostelService.listAllocations(activeOnly));
    }

    @PostMapping("/allocations")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<HostelAllocation> allocate(@Valid @RequestBody AllocateRequest request) {
        return ApiResponse.ok("Room allocated", hostelService.allocate(request));
    }

    @PatchMapping("/allocations/{id}/vacate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<HostelAllocation> vacate(@PathVariable Long id) {
        return ApiResponse.ok("Room vacated", hostelService.vacate(id));
    }
}