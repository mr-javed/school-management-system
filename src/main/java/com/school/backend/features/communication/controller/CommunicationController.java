package com.school.backend.features.communication.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.communication.dto.CommunicationDtos.SendMessageRequest;
import com.school.backend.features.communication.entity.DirectMessage;
import com.school.backend.features.communication.service.CommunicationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class CommunicationController {

    private final CommunicationService communicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<DirectMessage> send(
            Authentication authentication,
            @Valid @RequestBody SendMessageRequest request) {
        return ApiResponse.ok(
                "Message sent",
                communicationService.send(authentication.getName(), request));
    }

    @GetMapping("/inbox")
    public ApiResponse<List<DirectMessage>> inbox(Authentication authentication) {
        return ApiResponse.ok(communicationService.inbox(authentication.getName()));
    }

    @GetMapping("/sent")
    public ApiResponse<List<DirectMessage>> sent(Authentication authentication) {
        return ApiResponse.ok(communicationService.sent(authentication.getName()));
    }

    @GetMapping("/thread")
    public ApiResponse<List<DirectMessage>> thread(
            Authentication authentication,
            @RequestParam Long withUserId,
            @RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(
                communicationService.thread(authentication.getName(), withUserId, studentId));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unreadCount(Authentication authentication) {
        return ApiResponse.ok(Map.of("unread", communicationService.unreadCount(authentication.getName())));
    }

    @PatchMapping("/{id}/read")
    public ApiResponse<DirectMessage> markRead(@PathVariable Long id) {
        return ApiResponse.ok("Message marked as read", communicationService.markRead(id));
    }
}
