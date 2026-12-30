package com.school.backend.features.communication.service;

import com.school.backend.features.communication.dto.CommunicationDtos.SendMessageRequest;
import com.school.backend.features.communication.entity.DirectMessage;
import java.util.List;

public interface CommunicationService {

    DirectMessage send(String senderEmail, SendMessageRequest req);

    List<DirectMessage> inbox(String userEmail);

    List<DirectMessage> sent(String userEmail);

    List<DirectMessage> thread(String userEmail, Long otherUserId, Long studentId);

    long unreadCount(String userEmail);

    DirectMessage markRead(Long messageId);
}