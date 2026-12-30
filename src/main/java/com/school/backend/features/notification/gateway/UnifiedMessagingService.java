package com.school.backend.features.notification.gateway;

import com.school.backend.features.notification.channel.NotificationSender.SendCommand;
import com.school.backend.features.notification.channel.NotificationSender.SendResult;
import com.school.backend.features.notification.channel.NotificationSenderRegistry;
import com.school.backend.features.notification.entity.MessagingLog;
import com.school.backend.features.notification.repository.MessagingLogRepository;
import com.school.backend.features.students.entity.ParentGuardian;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UnifiedMessagingService {

    private final NotificationSenderRegistry senderRegistry;
    private final MessagingLogRepository logRepository;

    public List<String> availableChannels() {
        return senderRegistry.availableChannels();
    }

    public MessagingLog send(
            String channel, Long recipientUserId, String recipient, String subject, String message) {
        String normalized = channel.trim().toUpperCase(Locale.ROOT);
        SendResult result = senderRegistry.get(normalized)
                .send(new SendCommand(recipientUserId, recipient, subject, message));
        return saveLog(normalized, result.recipientLabel(), subject, message, result.status(), result.details());
    }

    public MessagingLog sendInApp(Long recipientUserId, String title, String message) {
        return send("IN_APP", recipientUserId, null, title, message);
    }

    public MessagingLog sendEmail(String email, String subject, String message) {
        return send("EMAIL", null, email, subject, message);
    }

    public MessagingLog sendSms(String phone, String message) {
        return send("SMS", null, phone, null, message);
    }

    public MessagingLog sendWhatsApp(String phone, String message) {
        return send("WHATSAPP", null, phone, null, message);
    }

    @Async("taskExecutor")
    public void notifyGuardianAllChannels(ParentGuardian guardian, String title, String message) {
        if (guardian == null) {
            return;
        }
        if (guardian.getUserId() != null) {
            sendInApp(guardian.getUserId(), title, message);
        }
        if (guardian.getEmail() != null && !guardian.getEmail().isBlank()) {
            sendEmail(guardian.getEmail(), title, message);
        }
        if (guardian.getPhone() != null && !guardian.getPhone().isBlank()) {
            sendSms(guardian.getPhone(), message);
            sendWhatsApp(guardian.getPhone(), message);
        }
    }

    private MessagingLog saveLog(
            String channel, String recipient, String subject, String message, String status, String details) {
        String preview = message != null && message.length() > 950
                ? message.substring(0, 950) + "..."
                : message;
        return logRepository.save(MessagingLog.builder()
                .channel(channel)
                .recipient(recipient != null ? recipient : "")
                .subject(subject)
                .messagePreview(preview)
                .status(status)
                .details(details)
                .attemptedAt(Instant.now())
                .build());
    }
}