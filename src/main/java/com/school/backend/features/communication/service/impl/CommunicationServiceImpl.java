package com.school.backend.features.communication.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.auth.entity.User;
import com.school.backend.features.auth.repository.UserRepository;
import com.school.backend.features.communication.dto.CommunicationDtos.SendMessageRequest;
import com.school.backend.features.communication.entity.DirectMessage;
import com.school.backend.features.communication.repository.DirectMessageRepository;
import com.school.backend.features.communication.service.CommunicationService;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommunicationServiceImpl implements CommunicationService {

    private final DirectMessageRepository messageRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public DirectMessage send(String senderEmail, SendMessageRequest req) {
        User sender = userRepository.findByEmailIgnoreCase(senderEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found: " + senderEmail));

        User recipient = userRepository.findById(req.getRecipientUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Recipient not found: " + req.getRecipientUserId()));

        String threadKey = buildThreadKey(sender.getId(), recipient.getId(), req.getStudentId());

        return messageRepository.save(DirectMessage.builder()
                .threadKey(threadKey)
                .studentId(req.getStudentId())
                .senderUserId(sender.getId())
                .senderName(sender.getFullName())
                .senderRole(sender.getRole().name())
                .recipientUserId(recipient.getId())
                .recipientName(req.getRecipientName() != null ? req.getRecipientName() : recipient.getFullName())
                .recipientRole(req.getRecipientRole() != null ? req.getRecipientRole() : recipient.getRole().name())
                .subject(req.getSubject())
                .body(req.getBody().trim())
                .attachmentUrl(req.getAttachmentUrl())
                .readFlag(false)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DirectMessage> inbox(String userEmail) {
        User user = getUser(userEmail);
        return messageRepository.findByRecipientUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DirectMessage> sent(String userEmail) {
        User user = getUser(userEmail);
        return messageRepository.findBySenderUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DirectMessage> thread(String userEmail, Long otherUserId, Long studentId) {
        User user = getUser(userEmail);
        String threadKey = buildThreadKey(user.getId(), otherUserId, studentId);
        return messageRepository.findByThreadKeyOrderByCreatedAtAsc(threadKey);
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(String userEmail) {
        User user = getUser(userEmail);
        return messageRepository.countByRecipientUserIdAndReadFlagFalse(user.getId());
    }

    @Override
    @Transactional
    public DirectMessage markRead(Long messageId) {
        DirectMessage msg = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found: " + messageId));
        msg.setReadFlag(true);
        msg.setReadAt(Instant.now());
        return messageRepository.save(msg);
    }

    private User getUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private String buildThreadKey(Long userA, Long userB, Long studentId) {
        long min = Math.min(userA, userB);
        long max = Math.max(userA, userB);
        return studentId != null
                ? "U" + min + "-U" + max + "-S" + studentId
                : "U" + min + "-U" + max;
    }
}