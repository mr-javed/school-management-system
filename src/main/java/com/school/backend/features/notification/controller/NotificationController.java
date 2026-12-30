package com.school.backend.features.notification.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.notification.dto.NotificationDtos.SendRequest;
import com.school.backend.features.notification.entity.Notification;
import com.school.backend.features.notification.service.NotificationService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ApiResponse<List<Notification>> list(
            @RequestParam(required = false) String email, Principal principal) {
        String targetEmail =
                (email != null && !email.isBlank())
                        ? email
                        : (principal != null ? principal.getName() : null);
        return ApiResponse.ok(notificationService.list(targetEmail));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Notification> send(@Valid @RequestBody SendRequest request) {
        return ApiResponse.ok("Notification sent", notificationService.send(request));
    }

    @PatchMapping("/{id}/read")
    public ApiResponse<Notification> markRead(@PathVariable Long id) {
        return ApiResponse.ok("Marked as read", notificationService.markRead(id));
    }
}