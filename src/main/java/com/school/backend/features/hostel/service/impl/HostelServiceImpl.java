package com.school.backend.features.hostel.service.impl;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.common.exception.DuplicateResourceException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.hostel.dto.HostelDtos.AllocateRequest;
import com.school.backend.features.hostel.dto.HostelDtos.BuildingRequest;
import com.school.backend.features.hostel.dto.HostelDtos.RoomRequest;
import com.school.backend.features.hostel.entity.HostelAllocation;
import com.school.backend.features.hostel.entity.HostelBuilding;
import com.school.backend.features.hostel.entity.HostelRoom;
import com.school.backend.features.hostel.repository.HostelAllocationRepository;
import com.school.backend.features.hostel.repository.HostelBuildingRepository;
import com.school.backend.features.hostel.repository.HostelRoomRepository;
import com.school.backend.features.hostel.service.HostelService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HostelServiceImpl implements HostelService {

    private final HostelBuildingRepository buildingRepository;
    private final HostelRoomRepository roomRepository;
    private final HostelAllocationRepository allocationRepository;

    @Override
    @Transactional(readOnly = true)
    public List<HostelBuilding> listBuildings() {
        return buildingRepository.findAll();
    }

    @Override
    @Transactional
    public HostelBuilding createBuilding(BuildingRequest req) {
        if (buildingRepository.existsByCodeIgnoreCase(req.getCode().trim())) {
            throw new DuplicateResourceException("Hostel building code exists: " + req.getCode());
        }
        return buildingRepository.save(HostelBuilding.builder()
                .name(req.getName().trim())
                .code(req.getCode().trim().toUpperCase())
                .genderType(req.getGenderType())
                .wardenName(req.getWardenName())
                .wardenPhone(req.getWardenPhone())
                .address(req.getAddress())
                .active(req.getActive() == null || req.getActive())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HostelRoom> listRooms(Long buildingId) {
        return buildingId != null
                ? roomRepository.findByBuildingId(buildingId)
                : roomRepository.findAll();
    }

    @Override
    @Transactional
    public HostelRoom createRoom(RoomRequest req) {
        HostelBuilding building = buildingRepository
                .findById(req.getBuildingId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Building not found: " + req.getBuildingId()));
        int cap = req.getCapacity() != null && req.getCapacity() > 0 ? req.getCapacity() : 2;
        return roomRepository.save(HostelRoom.builder()
                .building(building)
                .roomNumber(req.getRoomNumber().trim().toUpperCase())
                .floorNumber(req.getFloorNumber())
                .capacity(cap)
                .occupiedBeds(0)
                .roomType(req.getRoomType() != null ? req.getRoomType() : "STANDARD")
                .monthlyFee(req.getMonthlyFee())
                .available(req.getAvailable() == null || req.getAvailable())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HostelAllocation> listAllocations(boolean activeOnly) {
        return activeOnly ? allocationRepository.findByActiveTrue() : allocationRepository.findAll();
    }

    @Override
    @Transactional
    public HostelAllocation allocate(AllocateRequest req) {
        HostelRoom room = roomRepository
                .findById(req.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + req.getRoomId()));
        int occupied = room.getOccupiedBeds() != null ? room.getOccupiedBeds() : 0;
        int capacity = room.getCapacity() != null ? room.getCapacity() : 0;
        if (occupied >= capacity) {
            throw new BusinessRuleException("Room is already at full capacity");
        }
        int nextOccupied = occupied + 1;
        room.setOccupiedBeds(nextOccupied);
        room.setAvailable(nextOccupied < capacity);
        roomRepository.save(room);

        return allocationRepository.save(HostelAllocation.builder()
                .studentId(req.getStudentId())
                .studentName(req.getStudentName())
                .buildingId(req.getBuildingId())
                .roomId(room.getId())
                .roomNumber(room.getRoomNumber())
                .checkInDate(req.getCheckInDate() != null ? req.getCheckInDate() : LocalDate.now())
                .active(true)
                .build());
    }

    @Override
    @Transactional
    public HostelAllocation vacate(Long allocationId) {
        HostelAllocation alloc = allocationRepository
                .findById(allocationId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Allocation not found: " + allocationId));
        if (alloc.isActive()) {
            alloc.setActive(false);
            alloc.setCheckOutDate(LocalDate.now());
            allocationRepository.save(alloc);

            roomRepository.findById(alloc.getRoomId()).ifPresent(room -> {
                int occupied = room.getOccupiedBeds() != null ? room.getOccupiedBeds() : 0;
                int capacity = room.getCapacity() != null ? room.getCapacity() : 0;
                int nextOccupied = Math.max(0, occupied - 1);
                room.setOccupiedBeds(nextOccupied);
                room.setAvailable(nextOccupied < capacity);
                roomRepository.save(room);
            });
        }
        return alloc;
    }
}