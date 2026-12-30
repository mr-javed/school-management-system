package com.school.backend.features.departments.service;

import com.school.backend.features.departments.dto.DepartmentDto.Request;
import com.school.backend.features.departments.entity.Department;
import java.util.List;

public interface DepartmentService {

    List<Department> findAll();

    Department findById(Long id);

    Department create(Request req);

    Department update(Long id, Request req);

    void delete(Long id);
}