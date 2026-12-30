package com.school.backend.features.media.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.media.dto.MediaDtos.Response;
import com.school.backend.features.media.entity.MediaAsset;
import com.school.backend.features.media.repository.MediaAssetRepository;
import com.school.backend.features.media.service.MediaAssetService;
import com.school.backend.features.media.storage.FileStorageRegistry;
import com.school.backend.features.media.storage.FileStorageService;
import com.school.backend.features.media.storage.FileStorageService.StoredFile;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class MediaAssetServiceImpl implements MediaAssetService {

    private final MediaAssetRepository mediaAssetRepository;
    private final FileStorageRegistry storageRegistry;

    @Override
    @Transactional
    public Response upload(MultipartFile file, String folder) {
        FileStorageService storage = storageRegistry.getActive();
        StoredFile stored = storage.store(file, folder);

        MediaAsset saved = mediaAssetRepository.save(MediaAsset.builder()
                .fileName(stored.fileName())
                .folder(stored.folder())
                .contentType(stored.contentType())
                .sizeBytes(stored.sizeBytes())
                .url(stored.publicUrl())
                .storageProvider(storage.providerCode())
                .storageKey(stored.storageKey())
                .build());

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Response> list(String folder) {
        List<MediaAsset> items =
                (folder != null && !folder.isBlank())
                        ? mediaAssetRepository.findByFolderIgnoreCaseOrderByIdDesc(folder.trim())
                        : mediaAssetRepository.findAllByOrderByIdDesc();
        return items.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        MediaAsset asset = mediaAssetRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Media asset not found: " + id));

        String provider = asset.getStorageProvider() != null ? asset.getStorageProvider() : "LOCAL";
        String key = asset.getStorageKey() != null
                ? asset.getStorageKey()
                : asset.getFolder() + "/" + asset.getFileName();
        storageRegistry.get(provider).delete(key);

        mediaAssetRepository.delete(asset);
    }

    private Response toResponse(MediaAsset a) {
        return Response.builder()
                .id(a.getId())
                .fileName(a.getFileName())
                .folder(a.getFolder())
                .contentType(a.getContentType())
                .sizeBytes(a.getSizeBytes())
                .url(a.getUrl())
                .storageProvider(a.getStorageProvider())
                .build();
    }
}