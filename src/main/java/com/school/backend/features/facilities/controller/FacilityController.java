package com.school.backend.features.facilities.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.facilities.dto.FacilityDto.Request;
import com.school.backend.features.facilities.entity.Facility;
import com.school.backend.features.facilities.service.FacilityService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/facilities")
@RequiredArgsConstructor
public class FacilityController {

    private final FacilityService facilityService;

    @GetMapping
    public ApiResponse<List<Facility>> list() {
        return ApiResponse.ok(facilityService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<Facility> get(@PathVariable Long id) {
        return ApiResponse.ok(facilityService.getById(id));
    }

    @GetMapping("/slug/{slug}")
    public ApiResponse<Facility> bySlug(@PathVariable String slug) {
        return ApiResponse.ok(facilityService.getBySlug(slug));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<Facility> create(@Valid @RequestBody Request request) {
        return ApiResponse.ok("Facility created", facilityService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<Facility> update(
            @PathVariable Long id, @Valid @RequestBody Request request) {
        return ApiResponse.ok("Facility updated", facilityService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        facilityService.delete(id);
        return ApiResponse.ok("Facility deleted", null);
    }
}