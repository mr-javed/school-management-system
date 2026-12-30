package com.school.backend.common.web;

import com.school.backend.common.data.ModuleFeatureRecord;
import com.school.backend.common.data.ModuleFeatureService;
import com.school.backend.common.dto.ApiResponse;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/module-features")
@RequiredArgsConstructor
public class ModuleFeatureController {

    private final ModuleFeatureService moduleFeatureService;

    public record RecordRequest(
            @NotBlank String moduleKey,
            @NotBlank String featureKey,
            String title,
            Boolean enabled,
            String configJson) {}

    @GetMapping
    public ApiResponse<List<ModuleFeatureRecord>> list(
            @RequestParam(required = false) String moduleKey) {
        return ApiResponse.ok(moduleFeatureService.listByModule(moduleKey));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<ModuleFeatureRecord> upsert(@RequestBody RecordRequest request) {
        return ApiResponse.ok(
                "Module feature saved",
                moduleFeatureService.upsert(
                        request.moduleKey(),
                        request.featureKey(),
                        request.title(),
                        request.enabled(),
                        request.configJson()));
    }
}