package com.school.backend.features.timetable.repository;

import com.school.backend.features.timetable.entity.PeriodSlot;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PeriodSlotRepository extends JpaRepository<PeriodSlot, Long> {
    List<PeriodSlot> findAllByOrderBySlotOrderAsc();
}