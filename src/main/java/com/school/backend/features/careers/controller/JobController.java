package com.school.backend.features.careers.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.careers.dto.JobDto.ApplicationView;
import com.school.backend.features.careers.dto.JobDto.ApplyRequest;
import com.school.backend.features.careers.dto.JobDto.Request;
import com.school.backend.features.careers.dto.JobDto.Response;
import com.school.backend.features.careers.entity.JobOpeningStatus;
import com.school.backend.features.careers.service.JobService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/careers/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping
    public ApiResponse<List<Response>> list(
            @RequestParam(required = false) JobOpeningStatus status) {
        return ApiResponse.ok(jobService.listJobs(status));
    }

    @GetMapping("/{id}")
    public ApiResponse<Response> get(@PathVariable Long id) {
        return ApiResponse.ok(jobService.getJob(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Response> create(@Valid @RequestBody Request request) {
        return ApiResponse.ok("Job opening created", jobService.createJob(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Response> update(
            @PathVariable Long id, @Valid @RequestBody Request request) {
        return ApiResponse.ok("Job opening updated", jobService.updateJob(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        jobService.deleteJob(id);
        return ApiResponse.ok("Job opening deleted", null);
    }

    @PostMapping("/{id}/apply")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ApplicationView> apply(
            @PathVariable Long id, @Valid @RequestBody ApplyRequest request) {
        return ApiResponse.ok("Application submitted", jobService.apply(id, request));
    }
}