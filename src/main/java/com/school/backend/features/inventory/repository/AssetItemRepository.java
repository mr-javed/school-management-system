package com.school.backend.features.inventory.repository;

import com.school.backend.features.inventory.entity.AssetItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetItemRepository extends JpaRepository<AssetItem, Long> {
    boolean existsByAssetTagIgnoreCase(String assetTag);
}