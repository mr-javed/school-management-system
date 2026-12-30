package com.school.backend.features.school_profile.repository;

import com.school.backend.features.school_profile.entity.SchoolHoliday;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolHolidayRepository extends JpaRepository<SchoolHoliday, Long> {
    List<SchoolHoliday> findAllByOrderByStartDateAsc();

    List<SchoolHoliday> findByBranchIdOrderByStartDateAsc(Long branchId);
}