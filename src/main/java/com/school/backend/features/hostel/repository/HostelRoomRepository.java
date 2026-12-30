package com.school.backend.features.hostel.repository;

import com.school.backend.features.hostel.entity.HostelRoom;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HostelRoomRepository extends JpaRepository<HostelRoom, Long> {
    List<HostelRoom> findByBuildingId(Long buildingId);
}