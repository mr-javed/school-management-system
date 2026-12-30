package com.school.backend.features.communication.repository;

import com.school.backend.features.communication.entity.DirectMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DirectMessageRepository extends JpaRepository<DirectMessage, Long> {

    List<DirectMessage> findByThreadKeyOrderByCreatedAtAsc(String threadKey);

    List<DirectMessage> findByRecipientUserIdOrderByCreatedAtDesc(Long recipientUserId);

    List<DirectMessage> findBySenderUserIdOrderByCreatedAtDesc(Long senderUserId);

    List<DirectMessage> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    long countByRecipientUserIdAndReadFlagFalse(Long recipientUserId);
}