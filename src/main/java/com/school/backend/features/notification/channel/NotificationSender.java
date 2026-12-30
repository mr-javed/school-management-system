package com.school.backend.features.notification.channel;

public interface NotificationSender {

    String channel(); // IN_APP, EMAIL, SMS, WHATSAPP, PUSH, TELEGRAM

    SendResult send(SendCommand command);

    record SendCommand(Long recipientUserId, String recipient, String subject, String message) {}

    record SendResult(String recipientLabel, String status, String details) {}
}