package com.school.backend.features.ai_automation.service;

import java.util.List;
import java.util.Map;

public interface DatabaseBackupService {

    Map<String, Object> runBackup(boolean forceManual);

    List<Map<String, Object>> listBackups();
}
