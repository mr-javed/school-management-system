package com.school.backend.features.inventory.repository;

import com.school.backend.features.inventory.entity.AssetAllocation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetAllocationRepository extends JpaRepository<AssetAllocation, Long> {
    List<AssetAllocation> findByAssetId(Long assetId);
}