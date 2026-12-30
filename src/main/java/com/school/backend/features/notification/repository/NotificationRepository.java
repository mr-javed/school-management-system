package com.school.backend.features.notification.repository;

import com.school.backend.features.notification.entity.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientEmailIgnoreCaseOrderByIdDesc(String recipientEmail);

    List<Notification> findByRecipientUserIdOrderByIdDesc(Long recipientUserId);

    List<Notification> findAllByOrderByIdDesc();
}