package com.school.backend.features.students.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.students.entity.StudentProfile;
import com.school.backend.features.students.service.ParentPortalService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/parent-portal")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('PARENT','ADMIN','SUPER_ADMIN')")
public class ParentPortalController {

    private final ParentPortalService parentPortalService;

    @GetMapping("/children")
    public ApiResponse<List<StudentProfile>> myChildren(Authentication authentication) {
        return ApiResponse.ok(parentPortalService.getMyChildren(authentication.getName()));
    }

    @GetMapping("/children/{studentId}/overview")
    public ApiResponse<Map<String, Object>> childOverview(
            Authentication authentication,
            @PathVariable Long studentId) {
        return ApiResponse.ok(
                parentPortalService.getChildOverview(authentication.getName(), studentId));
    }
}
