package com.school.backend.features.class_representatives.repository;

import com.school.backend.features.class_representatives.entity.ClassRepresentative;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassRepRepository extends JpaRepository<ClassRepresentative, Long> {
    List<ClassRepresentative> findByClassId(Long classId);
}