package com.school.backend.features.admissions.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.dto.PageResponse;
import com.school.backend.features.admissions.dto.AdmissionDtos.EnquiryRequest;
import com.school.backend.features.admissions.dto.AdmissionDtos.EnquiryResponse;
import com.school.backend.features.admissions.entity.EnquiryStatus;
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
@RequestMapping("/api/v1/admissions/enquiries")
@RequiredArgsConstructor
public class AdmissionEnquiryController {

    private final AdmissionService admissionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<PageResponse<EnquiryResponse>> list(
            @RequestParam(required = false) EnquiryStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(admissionService.listEnquiries(
                status, PageRequest.of(page, size, Sort.by("id").descending())));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EnquiryResponse> create(@Valid @RequestBody EnquiryRequest request) {
        return ApiResponse.ok("Enquiry submitted", admissionService.createEnquiry(request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<EnquiryResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam EnquiryStatus status,
            @RequestParam(required = false) String notes) {
        return ApiResponse.ok(
                "Enquiry updated", admissionService.updateEnquiryStatus(id, status, notes));
    }
}