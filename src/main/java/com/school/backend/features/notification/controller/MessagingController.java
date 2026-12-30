package com.school.backend.features.notification.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.notification.entity.MessagingLog;
import com.school.backend.features.notification.gateway.UnifiedMessagingService;
import com.school.backend.features.notification.repository.MessagingLogRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/messaging")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
public class MessagingController {

    private final UnifiedMessagingService messagingService;
    private final MessagingLogRepository logRepository;

    @Data
    public static class TestMessageRequest {
        @NotBlank private String channel; // IN_APP, EMAIL, SMS, WHATSAPP (or any registered sender)
        private Long recipientUserId;
        private String recipient; // email or phone
        private String subject;
        @NotBlank private String message;
    }

    @GetMapping("/channels")
    public ApiResponse<List<String>> channels() {
        return ApiResponse.ok(messagingService.availableChannels());
    }

    @PostMapping("/send")
    public ApiResponse<MessagingLog> send(@Valid @RequestBody TestMessageRequest req) {
        MessagingLog result = messagingService.send(
                req.getChannel(),
                req.getRecipientUserId(),
                req.getRecipient(),
                req.getSubject(),
                req.getMessage());
        return ApiResponse.ok("Message processed", result);
    }

    @GetMapping("/logs")
    public ApiResponse<List<MessagingLog>> logs(@RequestParam(required = false) String channel) {
        return ApiResponse.ok(channel != null && !channel.isBlank()
                ? logRepository.findByChannelIgnoreCaseOrderByAttemptedAtDesc(channel)
                : logRepository.findTop100ByOrderByAttemptedAtDesc());
    }
}