package com.school.backend.features.attendance.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.attendance.dto.AttendanceDtos.LeaveDecisionRequest;
import com.school.backend.features.attendance.dto.AttendanceDtos.LeaveRequestCreate;
import com.school.backend.features.attendance.entity.LeaveRequest;
import com.school.backend.features.attendance.entity.LeaveStatus;
import com.school.backend.features.attendance.service.LeaveService;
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
@RequestMapping("/api/v1/leaves")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveService leaveService;

    @GetMapping
    public ApiResponse<List<LeaveRequest>> list(
            @RequestParam(required = false) LeaveStatus status) {
        return ApiResponse.ok(leaveService.listLeaves(status));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<LeaveRequest> create(@Valid @RequestBody LeaveRequestCreate request) {
        return ApiResponse.ok("Leave request submitted", leaveService.createLeave(request));
    }

    @PatchMapping("/{id}/decision")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<LeaveRequest> decide(
            @PathVariable Long id, @Valid @RequestBody LeaveDecisionRequest request) {
        return ApiResponse.ok("Leave decision saved", leaveService.decideLeave(id, request));
    }
}