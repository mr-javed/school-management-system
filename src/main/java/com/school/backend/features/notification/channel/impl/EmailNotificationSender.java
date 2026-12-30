package com.school.backend.features.notification.channel.impl;

import com.school.backend.features.notification.channel.NotificationSender;
import com.school.backend.features.notification.gateway.EmailGatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailNotificationSender implements NotificationSender {

    private final EmailGatewayService emailGateway;

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public SendResult send(SendCommand command) {
        String recipient = command.recipient() != null ? command.recipient() : "";
        String outcome = emailGateway.send(recipient, command.subject(), command.message());
        boolean failed = outcome.startsWith("FAILED");
        return new SendResult(recipient, failed ? "FAILED" : outcome, failed ? outcome : null);
    }
}