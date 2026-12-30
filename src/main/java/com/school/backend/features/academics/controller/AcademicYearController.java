package com.school.backend.features.academics.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.academics.dto.AcademicDtos.AcademicYearRequest;
import com.school.backend.features.academics.entity.AcademicYear;
import com.school.backend.features.academics.service.AcademicStructureService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/academics/years")
@RequiredArgsConstructor
public class AcademicYearController {

    private final AcademicStructureService academicStructureService;

    @GetMapping
    public ApiResponse<List<AcademicYear>> list() {
        return ApiResponse.ok(academicStructureService.listYears());
    }

    @GetMapping("/current")
    public ApiResponse<AcademicYear> current() {
        return ApiResponse.ok(academicStructureService.getCurrentYear());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<AcademicYear> create(@Valid @RequestBody AcademicYearRequest request) {
        return ApiResponse.ok("Academic year created", academicStructureService.createYear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<AcademicYear> update(
            @PathVariable Long id, @Valid @RequestBody AcademicYearRequest request) {
        return ApiResponse.ok("Academic year updated", academicStructureService.updateYear(id, request));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<AcademicYear> activate(@PathVariable Long id) {
        return ApiResponse.ok("Academic year activated", academicStructureService.activateYear(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        academicStructureService.deleteYear(id);
        return ApiResponse.ok("Academic year deleted", null);
    }
}