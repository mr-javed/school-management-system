package com.school.backend.common.audit;

public interface AuditLogService {

    void record(String action, String entityType, String entityId, String details, String ipAddress);
}