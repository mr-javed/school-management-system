package com.school.backend.features.notices.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.notices.dto.NoticeDto.Request;
import com.school.backend.features.notices.entity.Notice;
import com.school.backend.features.notices.service.NoticeService;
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
@RequestMapping("/api/v1/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping
    public ApiResponse<List<Notice>> list() {
        return ApiResponse.ok(noticeService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<Notice> get(@PathVariable Long id) {
        return ApiResponse.ok(noticeService.getById(id));
    }

    @GetMapping("/slug/{slug}")
    public ApiResponse<Notice> bySlug(@PathVariable String slug) {
        return ApiResponse.ok(noticeService.getBySlug(slug));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF','TEACHER','CLASS_REP')")
    public ApiResponse<Notice> create(@Valid @RequestBody Request request) {
        return ApiResponse.ok("Notice published", noticeService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF','TEACHER')")
    public ApiResponse<Notice> update(
            @PathVariable Long id, @Valid @RequestBody Request request) {
        return ApiResponse.ok("Notice updated", noticeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return ApiResponse.ok("Notice deleted", null);
    }
}