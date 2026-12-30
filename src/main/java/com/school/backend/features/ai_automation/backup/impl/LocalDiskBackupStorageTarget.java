package com.school.backend.features.ai_automation.backup.impl;

import com.school.backend.features.ai_automation.backup.BackupStorageTarget;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LocalDiskBackupStorageTarget implements BackupStorageTarget {

    @Value("${app.backup.dir:./backups}")
    private String backupDir;

    @Override
    public String targetCode() {
        return "LOCAL";
    }

    @Override
    public String store(Path backupFile) {
        try {
            Path dir = Path.of(backupDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            Path destination = dir.resolve(backupFile.getFileName().toString()).normalize();
            if (!destination.startsWith(dir)) {
                throw new IllegalArgumentException("Invalid backup filename");
            }
            if (!backupFile.toAbsolutePath().normalize().equals(destination)) {
                Files.copy(backupFile, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            return destination.getFileName().toString();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store backup locally", e);
        }
    }

    @Override
    public List<Map<String, Object>> listBackups() {
        Path dir = Path.of(backupDir);
        if (!Files.exists(dir)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(dir)) {
            return stream
                    .filter(p -> p.toString().endsWith(".sql"))
                    .sorted(Comparator.comparingLong(this::lastModifiedMillis).reversed())
                    .map(p -> {
                        Map<String, Object> row = new LinkedHashMap<>();
                        row.put("fileName", p.getFileName().toString());
                        try {
                            row.put("sizeBytes", Files.size(p));
                            row.put("createdAt", Files.getLastModifiedTime(p).toInstant().toString());
                        } catch (IOException ignored) {
                        }
                        return row;
                    })
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    @Override
    public int cleanupOlderThanDays(int retentionDays) {
        if (retentionDays <= 0) {
            return 0;
        }
        Path dir = Path.of(backupDir);
        if (!Files.exists(dir)) {
            return 0;
        }
        Instant cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS);
        int deleted = 0;
        try (Stream<Path> stream = Files.list(dir)) {
            for (Path p : stream.filter(f -> f.toString().endsWith(".sql")).toList()) {
                if (Files.getLastModifiedTime(p).toInstant().isBefore(cutoff)) {
                    Files.deleteIfExists(p);
                    deleted++;
                }
            }
        } catch (IOException e) {
            log.warn("Backup cleanup warning", e);
        }
        return deleted;
    }

    private long lastModifiedMillis(Path p) {
        try {
            return Files.getLastModifiedTime(p).toMillis();
        } catch (IOException e) {
            return 0L;
        }
    }
}
