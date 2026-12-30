package com.school.backend.features.notification.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.notification.dto.NotificationDtos.SendRequest;
import com.school.backend.features.notification.entity.Notification;
import com.school.backend.features.notification.entity.NotificationChannel;
import com.school.backend.features.notification.repository.NotificationRepository;
import com.school.backend.features.notification.service.NotificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Notification> list(String recipientEmail) {
        if (recipientEmail != null && !recipientEmail.isBlank()) {
            return notificationRepository.findByRecipientEmailIgnoreCaseOrderByIdDesc(
                    recipientEmail.trim());
        }
        return notificationRepository.findAllByOrderByIdDesc();
    }

    @Override
    @Transactional
    public Notification send(SendRequest req) {
        return notificationRepository.save(Notification.builder()
                .recipientEmail(req.getRecipientEmail().trim().toLowerCase())
                .recipientUserId(req.getRecipientUserId())
                .title(req.getTitle().trim())
                .message(req.getMessage().trim())
                .channel(req.getChannel() != null ? req.getChannel() : NotificationChannel.IN_APP)
                .actionUrl(req.getActionUrl())
                .readFlag(false)
                .build());
    }

    @Override
    @Transactional
    public Notification markRead(Long id) {
        Notification n = notificationRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + id));
        n.setReadFlag(true);
        return notificationRepository.save(n);
    }
}