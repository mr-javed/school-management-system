package com.school.backend.features.events_gallery.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.events_gallery.dto.SchoolEventDtos.GalleryItemRequest;
import com.school.backend.features.events_gallery.dto.SchoolEventDtos.Request;
import com.school.backend.features.events_gallery.entity.EventGalleryItem;
import com.school.backend.features.events_gallery.entity.SchoolEvent;
import com.school.backend.features.events_gallery.service.SchoolEventService;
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
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class SchoolEventController {

    private final SchoolEventService schoolEventService;

    @GetMapping
    public ApiResponse<List<SchoolEvent>> list() {
        return ApiResponse.ok(schoolEventService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<SchoolEvent> get(@PathVariable Long id) {
        return ApiResponse.ok(schoolEventService.getById(id));
    }

    @GetMapping("/slug/{slug}")
    public ApiResponse<SchoolEvent> bySlug(@PathVariable String slug) {
        return ApiResponse.ok(schoolEventService.getBySlug(slug));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<SchoolEvent> create(@Valid @RequestBody Request request) {
        return ApiResponse.ok("Event created", schoolEventService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<SchoolEvent> update(
            @PathVariable Long id, @Valid @RequestBody Request request) {
        return ApiResponse.ok("Event updated", schoolEventService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        schoolEventService.delete(id);
        return ApiResponse.ok("Event deleted", null);
    }

    @GetMapping("/{id}/gallery")
    public ApiResponse<List<EventGalleryItem>> gallery(@PathVariable Long id) {
        return ApiResponse.ok(schoolEventService.gallery(id));
    }

    @PostMapping("/{id}/gallery")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<EventGalleryItem> addGalleryItem(
            @PathVariable Long id, @Valid @RequestBody GalleryItemRequest request) {
        return ApiResponse.ok("Gallery item added", schoolEventService.addGalleryItem(id, request));
    }
}