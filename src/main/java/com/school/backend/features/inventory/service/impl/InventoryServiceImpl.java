package com.school.backend.features.inventory.service.impl;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.common.exception.DuplicateResourceException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.inventory.dto.InventoryDtos.AllocateRequest;
import com.school.backend.features.inventory.dto.InventoryDtos.AssetRequest;
import com.school.backend.features.inventory.entity.AssetAllocation;
import com.school.backend.features.inventory.entity.AssetItem;
import com.school.backend.features.inventory.entity.AssetStatus;
import com.school.backend.features.inventory.repository.AssetAllocationRepository;
import com.school.backend.features.inventory.repository.AssetItemRepository;
import com.school.backend.features.inventory.service.InventoryService;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final AssetItemRepository assetRepository;
    private final AssetAllocationRepository allocationRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AssetItem> listAssets() {
        return assetRepository.findAll();
    }

    @Override
    @Transactional
    public AssetItem createAsset(AssetRequest req) {
        String tag =
                (req.getAssetTag() != null && !req.getAssetTag().isBlank())
                        ? req.getAssetTag().trim().toUpperCase()
                        : "AST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        if (assetRepository.existsByAssetTagIgnoreCase(tag)) {
            throw new DuplicateResourceException("Asset tag already exists: " + tag);
        }
        int qty =
                req.getTotalQuantity() != null && req.getTotalQuantity() > 0
                        ? req.getTotalQuantity()
                        : 1;
        return assetRepository.save(AssetItem.builder()
                .assetTag(tag)
                .name(req.getName().trim())
                .category(req.getCategory())
                .location(req.getLocation())
                .totalQuantity(qty)
                .availableQuantity(qty)
                .unitValue(req.getUnitValue())
                .status(req.getStatus() != null ? req.getStatus() : AssetStatus.AVAILABLE)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetAllocation> listAllocations() {
        return allocationRepository.findAll();
    }

    @Override
    @Transactional
    public AssetAllocation allocate(AllocateRequest req) {
        AssetItem asset = assetRepository
                .findById(req.getAssetId())
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found: " + req.getAssetId()));
        int qty = req.getQuantity() != null && req.getQuantity() > 0 ? req.getQuantity() : 1;
        int available = asset.getAvailableQuantity() != null ? asset.getAvailableQuantity() : 0;
        if (available < qty) {
            throw new BusinessRuleException("Insufficient available asset quantity");
        }
        int nextAvail = available - qty;
        asset.setAvailableQuantity(nextAvail);
        if (nextAvail == 0) {
            asset.setStatus(AssetStatus.ALLOCATED);
        }
        assetRepository.save(asset);

        return allocationRepository.save(AssetAllocation.builder()
                .assetId(asset.getId())
                .assetName(asset.getName())
                .assigneeType(req.getAssigneeType().trim().toUpperCase())
                .assigneeId(req.getAssigneeId())
                .assigneeName(req.getAssigneeName())
                .quantity(qty)
                .allocatedDate(LocalDate.now())
                .returned(false)
                .build());
    }
}