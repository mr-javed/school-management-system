package com.school.backend.features.ai_automation.service.impl;

import com.school.backend.features.ai_automation.backup.BackupStorageRegistry;
import com.school.backend.features.ai_automation.backup.BackupStorageTarget;
import com.school.backend.features.ai_automation.service.DatabaseBackupService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DatabaseBackupServiceImpl implements DatabaseBackupService {

    private final BackupStorageRegistry backupStorageRegistry;

    @Value("${app.backup.enabled:false}")
    private boolean enabled;

    @Value("${app.backup.mysqldump-path:mysqldump}")
    private String mysqldumpPath;

    @Value("${app.backup.retention-days:14}")
    private int retentionDays;

    @Value("${DB_HOST:localhost}")
    private String dbHost;

    @Value("${DB_PORT:3306}")
    private String dbPort;

    @Value("${DB_NAME:school_management}")
    private String dbName;

    @Value("${DB_USERNAME:root}")
    private String dbUsername;

    @Value("${DB_PASSWORD:}")
    private String dbPassword;

    @Override
    public Map<String, Object> runBackup(boolean forceManual) {
        if (!enabled && !forceManual) {
            return Map.of("status", "SKIPPED", "reason", "app.backup.enabled is false");
        }

        Path tempDir = null;
        Path dumpFile = null;
        Path errFile = null;
        try {
            tempDir = Files.createTempDirectory("school-db-backup-");
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            dumpFile = tempDir.resolve(dbName + "-" + stamp + ".sql");
            errFile = tempDir.resolve("mysqldump-err.log");

            ProcessBuilder pb = new ProcessBuilder(
                    mysqldumpPath,
                    "-h", dbHost,
                    "-P", dbPort,
                    "-u", dbUsername,
                    "--single-transaction",
                    "--routines",
                    "--triggers",
                    dbName);

            if (dbPassword != null && !dbPassword.isBlank()) {
                pb.environment().put("MYSQL_PWD", dbPassword);
            }
            pb.redirectOutput(dumpFile.toFile());
            pb.redirectError(errFile.toFile());

            Process process = pb.start();
            boolean finished = process.waitFor(5, TimeUnit.MINUTES);
            if (!finished) {
                process.destroyForcibly();
                return Map.of("status", "FAILED", "reason", "mysqldump timed out after 5 minutes");
            }
            if (process.exitValue() != 0) {
                String err = Files.readString(errFile, StandardCharsets.UTF_8);
                log.error("mysqldump failed (exit {}): {}", process.exitValue(), err);
                return Map.of("status", "FAILED", "exitCode", process.exitValue(), "reason", err.trim());
            }

            long sizeBytes = Files.size(dumpFile);
            BackupStorageTarget target = backupStorageRegistry.getActive();
            String storedRef = target.store(dumpFile);
            int deletedOld = target.cleanupOlderThanDays(retentionDays);

            log.info("Database backup stored via {}: {} ({} bytes)", target.targetCode(), storedRef, sizeBytes);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("status", "SUCCESS");
            result.put("storageTarget", target.targetCode());
            result.put("fileName", storedRef);
            result.put("sizeBytes", sizeBytes);
            result.put("expiredBackupsDeleted", deletedOld);
            return result;
        } catch (Exception e) {
            log.error("Database backup failed", e);
            return Map.of("status", "FAILED", "reason", e.getMessage() != null ? e.getMessage() : "Backup error");
        } finally {
            deleteQuietly(dumpFile);
            deleteQuietly(errFile);
            deleteQuietly(tempDir);
        }
    }

    @Override
    public List<Map<String, Object>> listBackups() {
        return backupStorageRegistry.getActive().listBackups();
    }

    private void deleteQuietly(Path path) {
        if (path != null) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException ignored) {
            }
        }
    }
}
