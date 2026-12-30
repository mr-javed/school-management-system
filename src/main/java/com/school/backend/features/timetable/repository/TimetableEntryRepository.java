package com.school.backend.features.timetable.repository;

import com.school.backend.features.timetable.entity.TimetableEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, Long> {
    List<TimetableEntry> findByClassId(Long classId);

    List<TimetableEntry> findByTeacherId(Long teacherId);
}