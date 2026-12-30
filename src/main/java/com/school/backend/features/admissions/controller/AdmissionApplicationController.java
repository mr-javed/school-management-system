package com.school.backend.features.admissions.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.dto.PageResponse;
import com.school.backend.features.admissions.dto.AdmissionDtos.ApplicationRequest;
import com.school.backend.features.admissions.dto.AdmissionDtos.ApplicationResponse;
import com.school.backend.features.admissions.dto.AdmissionDtos.ReviewRequest;
import com.school.backend.features.admissions.entity.AdmissionStatus;
import com.school.backend.features.admissions.service.AdmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
@RequestMapping("/api/v1/admissions/applications")
@RequiredArgsConstructor
public class AdmissionApplicationController {

    private final AdmissionService admissionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<PageResponse<ApplicationResponse>> list(
            @RequestParam(required = false) AdmissionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(admissionService.listApplications(
                status, PageRequest.of(page, size, Sort.by("id").descending())));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<ApplicationResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(admissionService.getApplication(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ApplicationResponse> submit(@Valid @RequestBody ApplicationRequest request) {
        return ApiResponse.ok("Application submitted", admissionService.submitApplication(request));
    }

    @PatchMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<ApplicationResponse> review(
            @PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return ApiResponse.ok("Application reviewed", admissionService.reviewApplication(id, request));
    }
}