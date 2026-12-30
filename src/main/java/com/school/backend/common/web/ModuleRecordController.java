package com.school.backend.common.web;

import com.school.backend.common.data.ModuleRecordService;
import com.school.backend.common.data.ModuleRecordService.RecordView;
import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.dto.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/v1/module-records")
@RequiredArgsConstructor
public class ModuleRecordController {

    private final ModuleRecordService moduleRecordService;

    public record RecordRequest(
            String moduleKey,
            String recordCode,
            @NotBlank String title,
            String status,
            String payloadJson) {}

    @GetMapping
    public ApiResponse<PageResponse<RecordView>> list(
            @RequestParam(required = false) String moduleKey,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(moduleRecordService.list(
                moduleKey, PageRequest.of(page, size, Sort.by("id").descending())));
    }

    @GetMapping("/{id}")
    public ApiResponse<RecordView> get(
            @PathVariable Long id, @RequestParam(required = false) String moduleKey) {
        return ApiResponse.ok(moduleRecordService.get(moduleKey, id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<RecordView> create(
            @RequestParam(required = false) String moduleKey,
            @Valid @RequestBody RecordRequest request) {
        String resolvedKey =
                (moduleKey != null && !moduleKey.isBlank()) ? moduleKey : request.moduleKey();
        if (resolvedKey == null || resolvedKey.isBlank()) {
            resolvedKey = "general";
        }
        return ApiResponse.ok(
                "Record created",
                moduleRecordService.create(
                        resolvedKey,
                        request.recordCode(),
                        request.title(),
                        request.status(),
                        request.payloadJson()));
    }

    @PutMapping("/{id}")
    public ApiResponse<RecordView> update(
            @PathVariable Long id,
            @RequestParam(required = false) String moduleKey,
            @Valid @RequestBody RecordRequest request) {
        return ApiResponse.ok(
                "Record updated",
                moduleRecordService.update(
                        moduleKey,
                        id,
                        request.recordCode(),
                        request.title(),
                        request.status(),
                        request.payloadJson()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @PathVariable Long id, @RequestParam(required = false) String moduleKey) {
        moduleRecordService.delete(moduleKey, id);
        return ApiResponse.ok("Record deleted", null);
    }
}