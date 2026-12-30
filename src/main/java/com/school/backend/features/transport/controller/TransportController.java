package com.school.backend.features.transport.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.transport.dto.TransportDtos.AllocationRequest;
import com.school.backend.features.transport.dto.TransportDtos.RouteRequest;
import com.school.backend.features.transport.dto.TransportDtos.StopRequest;
import com.school.backend.features.transport.dto.TransportDtos.VehicleRequest;
import com.school.backend.features.transport.entity.RouteStop;
import com.school.backend.features.transport.entity.StudentTransportAllocation;
import com.school.backend.features.transport.entity.TransportRoute;
import com.school.backend.features.transport.entity.Vehicle;
import com.school.backend.features.transport.service.TransportService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transport")
@RequiredArgsConstructor
public class TransportController {

    private final TransportService transportService;

    @GetMapping("/vehicles")
    public ApiResponse<List<Vehicle>> listVehicles() {
        return ApiResponse.ok(transportService.listVehicles());
    }

    @PostMapping("/vehicles")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<Vehicle> createVehicle(@Valid @RequestBody VehicleRequest request) {
        return ApiResponse.ok("Vehicle added", transportService.createVehicle(request));
    }

    @GetMapping("/routes")
    public ApiResponse<List<TransportRoute>> listRoutes() {
        return ApiResponse.ok(transportService.listRoutes());
    }

    @PostMapping("/routes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<TransportRoute> createRoute(@Valid @RequestBody RouteRequest request) {
        return ApiResponse.ok("Route created", transportService.createRoute(request));
    }

    @GetMapping("/routes/{routeId}/stops")
    public ApiResponse<List<RouteStop>> listStops(@PathVariable Long routeId) {
        return ApiResponse.ok(transportService.listStops(routeId));
    }

    @PostMapping("/routes/{routeId}/stops")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<RouteStop> addStop(
            @PathVariable Long routeId, @Valid @RequestBody StopRequest request) {
        return ApiResponse.ok("Stop added", transportService.addStop(routeId, request));
    }

    @GetMapping("/allocations")
    public ApiResponse<List<StudentTransportAllocation>> listAllocations(
            @RequestParam(required = false) Long routeId) {
        return ApiResponse.ok(transportService.listAllocations(routeId));
    }

    @PostMapping("/allocations")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<StudentTransportAllocation> allocate(
            @Valid @RequestBody AllocationRequest request) {
        return ApiResponse.ok(
                "Transport allocated", transportService.allocateStudent(request));
    }
}