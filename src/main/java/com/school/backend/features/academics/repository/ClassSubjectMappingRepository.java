package com.school.backend.features.academics.repository;

import com.school.backend.features.academics.entity.ClassSubjectMapping;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassSubjectMappingRepository extends JpaRepository<ClassSubjectMapping, Long> {
    List<ClassSubjectMapping> findBySchoolClassId(Long classId);

    List<ClassSubjectMapping> findByTeacherId(Long teacherId);
}