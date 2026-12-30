package com.school.backend.features.notification.gateway;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailGatewayService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.messaging.mail.enabled:false}")
    private boolean enabled;

    @Value("${app.messaging.mail.from:}")
    private String configuredFrom;

    @Value("${spring.mail.username:}")
    private String smtpUsername;

    @Value("${spring.mail.password:}")
    private String smtpPassword;

    public String send(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            return "FAILED: Missing recipient email";
        }
        if (!enabled) {
            log.info("[EMAIL skipped - app.messaging.mail.enabled=false] to={} subject={}", to, subject);
            return "SKIPPED_NOT_CONFIGURED";
        }
        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender == null || isBlank(smtpUsername) || isBlank(smtpPassword)) {
            log.info("[EMAIL skipped - SMTP credentials not configured] to={} subject={}", to, subject);
            return "SKIPPED_NOT_CONFIGURED";
        }
        try {
            String fromAddress = !isBlank(configuredFrom) ? configuredFrom.trim() : smtpUsername.trim();
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromAddress);
            msg.setTo(to.trim());
            msg.setSubject(subject != null ? subject : "School Notification");
            msg.setText(body != null ? body : "");
            sender.send(msg);
            return "SENT";
        } catch (Exception e) {
            log.error("Email send failed for {}", to, e);
            return "FAILED: " + e.getMessage();
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}