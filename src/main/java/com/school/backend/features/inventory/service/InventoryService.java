package com.school.backend.features.inventory.service;

import com.school.backend.features.inventory.dto.InventoryDtos.AllocateRequest;
import com.school.backend.features.inventory.dto.InventoryDtos.AssetRequest;
import com.school.backend.features.inventory.entity.AssetAllocation;
import com.school.backend.features.inventory.entity.AssetItem;
import java.util.List;

public interface InventoryService {

    List<AssetItem> listAssets();

    AssetItem createAsset(AssetRequest req);

    List<AssetAllocation> listAllocations();

    AssetAllocation allocate(AllocateRequest req);
}