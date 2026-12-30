package com.school.backend.features.ai_automation.backup;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public interface BackupStorageTarget {

    String targetCode(); // LOCAL, S3, GDRIVE

    String store(Path backupFile);

    List<Map<String, Object>> listBackups();

    int cleanupOlderThanDays(int retentionDays);
}
