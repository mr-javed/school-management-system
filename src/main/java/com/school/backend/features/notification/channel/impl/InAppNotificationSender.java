package com.school.backend.features.notification.channel.impl;

import com.school.backend.features.notification.channel.NotificationSender;
import com.school.backend.features.notification.entity.Notification;
import com.school.backend.features.notification.entity.NotificationChannel;
import com.school.backend.features.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InAppNotificationSender implements NotificationSender {

    private final NotificationRepository notificationRepository;

    @Override
    public String channel() {
        return "IN_APP";
    }

    @Override
    public SendResult send(SendCommand command) {
        if (command.recipientUserId() == null
                && (command.recipient() == null || command.recipient().isBlank())) {
            return new SendResult("unknown", "FAILED", "Missing recipientUserId or recipient email");
        }
        notificationRepository.save(Notification.builder()
                .recipientUserId(command.recipientUserId())
                .recipientEmail(
                        command.recipient() != null && !command.recipient().isBlank()
                                ? command.recipient().trim().toLowerCase()
                                : null)
                .title(command.subject() != null && !command.subject().isBlank()
                        ? command.subject()
                        : "Notification")
                .message(command.message())
                .channel(NotificationChannel.IN_APP)
                .readFlag(false)
                .build());
        String label = command.recipientUserId() != null
                ? "user:" + command.recipientUserId()
                : command.recipient().trim().toLowerCase();
        return new SendResult(label, "SENT", null);
    }
}