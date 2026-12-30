package com.school.backend.common.audit.impl;

import com.school.backend.common.audit.AuditLog;
import com.school.backend.common.audit.AuditLogRepository;
import com.school.backend.common.audit.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Value("${app.audit.enabled:true}")
    private boolean auditEnabled;

    @Override
    @Async("taskExecutor")
    public void record(String action, String entityType, String entityId, String details, String ipAddress) {
        if (!auditEnabled) {
            return;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actor = (auth != null && auth.isAuthenticated() && auth.getName() != null)
                ? auth.getName()
                : "SYSTEM";

        AuditLog log = AuditLog.builder()
                .actorEmail(actor)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .ipAddress(ipAddress)
                .build();
        auditLogRepository.save(log);
    }
}