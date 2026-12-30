package com.school.backend.features.notification.repository;

import com.school.backend.features.notification.entity.MessagingLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessagingLogRepository extends JpaRepository<MessagingLog, Long> {
    List<MessagingLog> findTop100ByOrderByAttemptedAtDesc();

    List<MessagingLog> findByChannelIgnoreCaseOrderByAttemptedAtDesc(String channel);
}