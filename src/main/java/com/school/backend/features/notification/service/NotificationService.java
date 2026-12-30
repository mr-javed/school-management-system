package com.school.backend.features.notification.service;

import com.school.backend.features.notification.dto.NotificationDtos.SendRequest;
import com.school.backend.features.notification.entity.Notification;
import java.util.List;

public interface NotificationService {

    List<Notification> list(String recipientEmail);

    Notification send(SendRequest req);

    Notification markRead(Long id);
}