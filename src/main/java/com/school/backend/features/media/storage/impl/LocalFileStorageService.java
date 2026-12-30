package com.school.backend.features.media.storage.impl;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.features.media.storage.FileStorageService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class LocalFileStorageService implements FileStorageService {

    @Value("${app.media.upload-dir:./uploads}")
    private String uploadDir;

    @Value("${app.media.public-base-url:http://localhost:8080/uploads}")
    private String publicBaseUrl;

    @Override
    public String providerCode() {
        return "LOCAL";
    }

    @Override
    public StoredFile store(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("Uploaded file must not be empty");
        }
        String safeFolder = sanitizeSegment(folder != null && !folder.isBlank() ? folder : "general");
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String cleanOriginal = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String storedName = UUID.randomUUID().toString().substring(0, 8) + "_" + cleanOriginal;

        try {
            Path root = Path.of(uploadDir).toAbsolutePath().normalize();
            Path targetDir = root.resolve(safeFolder).normalize();
            if (!targetDir.startsWith(root)) {
                throw new BusinessRuleException("Invalid upload folder");
            }
            Files.createDirectories(targetDir);

            Path targetFile = targetDir.resolve(storedName).normalize();
            if (!targetFile.startsWith(root)) {
                throw new BusinessRuleException("Invalid target file path");
            }
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);

            String key = safeFolder + "/" + storedName;
            String url = buildPublicUrl(key);
            return new StoredFile(
                    storedName,
                    safeFolder,
                    key,
                    url,
                    file.getSize(),
                    file.getContentType());
        } catch (IOException ex) {
            throw new BusinessRuleException("Failed to store file: " + ex.getMessage());
        }
    }

    @Override
    public void delete(String storageKey) {
        if (storageKey == null || storageKey.isBlank()) {
            return;
        }
        try {
            Path root = Path.of(uploadDir).toAbsolutePath().normalize();
            Path target = root.resolve(storageKey).normalize();
            if (target.startsWith(root)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException ignored) {
        }
    }

    private String buildPublicUrl(String key) {
        String base = publicBaseUrl.endsWith("/")
                ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1)
                : publicBaseUrl;
        if (base.endsWith("/api/v1")) {
            return base + "/files/" + key;
        }
        return base + "/" + key;
    }

    private String sanitizeSegment(String value) {
        String cleaned = value.trim().toLowerCase().replaceAll("[^a-z0-9_-]", "-");
        return cleaned.isBlank() ? "general" : cleaned;
    }
}