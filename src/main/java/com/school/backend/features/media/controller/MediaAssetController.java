package com.school.backend.features.media.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.media.dto.MediaDtos.Response;
import com.school.backend.features.media.service.MediaAssetService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
public class MediaAssetController {

    private final MediaAssetService mediaAssetService;

    @GetMapping("/public")
    public ApiResponse<List<Response>> publicAssets(
            @RequestParam(required = false) String folder) {
        return ApiResponse.ok(mediaAssetService.list(folder));
    }

    @GetMapping
    public ApiResponse<List<Response>> list(@RequestParam(required = false) String folder) {
        return ApiResponse.ok(mediaAssetService.list(folder));
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Response> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "general") String folder) {
        return ApiResponse.ok("File uploaded", mediaAssetService.upload(file, folder));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        mediaAssetService.delete(id);
        return ApiResponse.ok("Media deleted", null);
    }
}