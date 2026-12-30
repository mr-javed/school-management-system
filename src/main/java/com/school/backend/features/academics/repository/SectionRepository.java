package com.school.backend.features.academics.repository;

import com.school.backend.features.academics.entity.Section;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SectionRepository extends JpaRepository<Section, Long> {
    List<Section> findBySchoolClassId(Long classId);

    boolean existsBySchoolClassIdAndNameIgnoreCase(Long classId, String name);
}