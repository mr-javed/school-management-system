package com.school.backend.features.media.repository;

import com.school.backend.features.media.entity.MediaAsset;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaAssetRepository extends JpaRepository<MediaAsset, Long> {
    List<MediaAsset> findByFolderIgnoreCaseOrderByIdDesc(String folder);

    List<MediaAsset> findAllByOrderByIdDesc();
}