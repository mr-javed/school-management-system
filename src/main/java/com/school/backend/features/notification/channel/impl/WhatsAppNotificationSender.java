package com.school.backend.features.notification.channel.impl;

import com.school.backend.features.notification.channel.NotificationSender;
import com.school.backend.features.notification.gateway.SmsWhatsAppGatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WhatsAppNotificationSender implements NotificationSender {

    private final SmsWhatsAppGatewayService gateway;

    @Override
    public String channel() {
        return "WHATSAPP";
    }

    @Override
    public SendResult send(SendCommand command) {
        String recipient = command.recipient() != null ? command.recipient() : "";
        String outcome = gateway.sendWhatsApp(recipient, command.message());
        boolean failed = outcome.startsWith("FAILED");
        return new SendResult(recipient, failed ? "FAILED" : outcome, failed ? outcome : null);
    }
}