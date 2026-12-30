package com.school.backend.features.media.storage;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String providerCode(); // LOCAL, S3, R2, MINIO

    StoredFile store(MultipartFile file, String folder);

    void delete(String storageKey);

    record StoredFile(
            String fileName,
            String folder,
            String storageKey,
            String publicUrl,
            long sizeBytes,
            String contentType) {}
}