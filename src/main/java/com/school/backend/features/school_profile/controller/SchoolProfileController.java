package com.school.backend.features.school_profile.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.school_profile.dto.SchoolProfileDto.BranchRequest;
import com.school.backend.features.school_profile.dto.SchoolProfileDto.Request;
import com.school.backend.features.school_profile.entity.SchoolBranch;
import com.school.backend.features.school_profile.entity.SchoolProfile;
import com.school.backend.features.school_profile.service.SchoolProfileService;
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
@RequestMapping("/api/v1/school-profile")
@RequiredArgsConstructor
public class SchoolProfileController {

    private final SchoolProfileService schoolProfileService;

    @GetMapping
    public ApiResponse<SchoolProfile> getProfile() {
        return ApiResponse.ok(schoolProfileService.getProfile());
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<SchoolProfile> updateProfile(@Valid @RequestBody Request request) {
        return ApiResponse.ok("School profile updated", schoolProfileService.upsertProfile(request));
    }

    @GetMapping("/branches")
    public ApiResponse<List<SchoolBranch>> listBranches() {
        return ApiResponse.ok(schoolProfileService.listBranches());
    }

    @PostMapping("/branches")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<SchoolBranch> createBranch(@Valid @RequestBody BranchRequest request) {
        return ApiResponse.ok("Branch created", schoolProfileService.createBranch(request));
    }

    @PutMapping("/branches/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<SchoolBranch> updateBranch(
            @PathVariable Long id, @Valid @RequestBody BranchRequest request) {
        return ApiResponse.ok("Branch updated", schoolProfileService.updateBranch(id, request));
    }

    @DeleteMapping("/branches/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> deleteBranch(@PathVariable Long id) {
        schoolProfileService.deleteBranch(id);
        return ApiResponse.ok("Branch deleted", null);
    }
}