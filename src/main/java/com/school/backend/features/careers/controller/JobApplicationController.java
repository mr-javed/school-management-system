package com.school.backend.features.careers.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.careers.dto.JobDto.ApplicationStatusRequest;
import com.school.backend.features.careers.dto.JobDto.ApplicationView;
import com.school.backend.features.careers.service.JobService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/careers/applications")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
public class JobApplicationController {

    private final JobService jobService;

    @GetMapping
    public ApiResponse<List<ApplicationView>> list(@RequestParam(required = false) Long jobId) {
        return ApiResponse.ok(jobService.listApplications(jobId));
    }

    @PatchMapping("/{applicationId}/status")
    public ApiResponse<ApplicationView> updateStatus(
            @PathVariable Long applicationId, @Valid @RequestBody ApplicationStatusRequest request) {
        return ApiResponse.ok(
                "Application status updated",
                jobService.updateApplicationStatus(applicationId, request));
    }
}