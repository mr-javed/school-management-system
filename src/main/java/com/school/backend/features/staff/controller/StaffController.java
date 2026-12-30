package com.school.backend.features.staff.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.dto.PageResponse;
import com.school.backend.features.staff.dto.StaffDtos.CertificationRequest;
import com.school.backend.features.staff.dto.StaffDtos.CertificationView;
import com.school.backend.features.staff.dto.StaffDtos.EducationRequest;
import com.school.backend.features.staff.dto.StaffDtos.EducationView;
import com.school.backend.features.staff.dto.StaffDtos.ExperienceRequest;
import com.school.backend.features.staff.dto.StaffDtos.ExperienceView;
import com.school.backend.features.staff.dto.StaffDtos.Request;
import com.school.backend.features.staff.dto.StaffDtos.Response;
import com.school.backend.features.staff.entity.StaffCategory;
import com.school.backend.features.staff.entity.StaffStatus;
import com.school.backend.features.staff.service.StaffService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @GetMapping
    public ApiResponse<PageResponse<Response>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) StaffCategory category,
            @RequestParam(required = false) StaffStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(staffService.list(
                search, category, status, PageRequest.of(page, size, Sort.by("id").descending())));
    }

    @GetMapping("/{id}")
    public ApiResponse<Response> get(@PathVariable Long id) {
        return ApiResponse.ok(staffService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Response> create(@Valid @RequestBody Request request) {
        return ApiResponse.ok("Staff created", staffService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Response> update(
            @PathVariable Long id, @Valid @RequestBody Request request) {
        return ApiResponse.ok("Staff updated", staffService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        staffService.delete(id);
        return ApiResponse.ok("Staff deleted", null);
    }

    @GetMapping("/{id}/educations")
    public ApiResponse<List<EducationView>> educations(@PathVariable Long id) {
        return ApiResponse.ok(staffService.educations(id));
    }

    @PostMapping("/{id}/educations")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF','TEACHER')")
    public ApiResponse<EducationView> addEducation(
            @PathVariable Long id, @Valid @RequestBody EducationRequest request) {
        return ApiResponse.ok("Education added", staffService.addEducation(id, request));
    }

    @GetMapping("/{id}/experiences")
    public ApiResponse<List<ExperienceView>> experiences(@PathVariable Long id) {
        return ApiResponse.ok(staffService.experiences(id));
    }

    @PostMapping("/{id}/experiences")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF','TEACHER')")
    public ApiResponse<ExperienceView> addExperience(
            @PathVariable Long id, @Valid @RequestBody ExperienceRequest request) {
        return ApiResponse.ok("Experience added", staffService.addExperience(id, request));
    }

    @GetMapping("/{id}/certifications")
    public ApiResponse<List<CertificationView>> certifications(@PathVariable Long id) {
        return ApiResponse.ok(staffService.certifications(id));
    }

    @PostMapping("/{id}/certifications")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF','TEACHER')")
    public ApiResponse<CertificationView> addCertification(
            @PathVariable Long id, @Valid @RequestBody CertificationRequest request) {
        return ApiResponse.ok("Certification added", staffService.addCertification(id, request));
    }
}