package com.school.backend.features.hostel.service;

import com.school.backend.features.hostel.dto.HostelDtos.AllocateRequest;
import com.school.backend.features.hostel.dto.HostelDtos.BuildingRequest;
import com.school.backend.features.hostel.dto.HostelDtos.RoomRequest;
import com.school.backend.features.hostel.entity.HostelAllocation;
import com.school.backend.features.hostel.entity.HostelBuilding;
import com.school.backend.features.hostel.entity.HostelRoom;
import java.util.List;

public interface HostelService {

    List<HostelBuilding> listBuildings();

    HostelBuilding createBuilding(BuildingRequest req);

    List<HostelRoom> listRooms(Long buildingId);

    HostelRoom createRoom(RoomRequest req);

    List<HostelAllocation> listAllocations(boolean activeOnly);

    HostelAllocation allocate(AllocateRequest req);

    HostelAllocation vacate(Long allocationId);
}