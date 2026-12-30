package com.school.backend.features.departments.service.impl;

import com.school.backend.common.exception.DuplicateResourceException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.departments.dto.DepartmentDto.Request;
import com.school.backend.features.departments.entity.Department;
import com.school.backend.features.departments.repository.DepartmentRepository;
import com.school.backend.features.departments.service.DepartmentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Department findById(Long id) {
        return departmentRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + id));
    }

    @Override
    @Transactional
    public Department create(Request req) {
        if (departmentRepository.existsByCodeIgnoreCase(req.getCode().trim())) {
            throw new DuplicateResourceException("Department code already exists: " + req.getCode());
        }
        if (departmentRepository.existsByNameIgnoreCase(req.getName().trim())) {
            throw new DuplicateResourceException("Department name already exists: " + req.getName());
        }
        Department dept = Department.builder()
                .name(req.getName().trim())
                .code(req.getCode().trim().toUpperCase())
                .description(req.getDescription())
                .headOfDepartment(req.getHeadOfDepartment())
                .contactEmail(req.getContactEmail())
                .contactPhone(req.getContactPhone())
                .active(req.getActive() == null || req.getActive())
                .build();
        return departmentRepository.save(dept);
    }

    @Override
    @Transactional
    public Department update(Long id, Request req) {
        Department dept = findById(id);
        dept.setName(req.getName().trim());
        dept.setCode(req.getCode().trim().toUpperCase());
        dept.setDescription(req.getDescription());
        dept.setHeadOfDepartment(req.getHeadOfDepartment());
        dept.setContactEmail(req.getContactEmail());
        dept.setContactPhone(req.getContactPhone());
        if (req.getActive() != null) {
            dept.setActive(req.getActive());
        }
        return departmentRepository.save(dept);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        departmentRepository.delete(findById(id));
    }
}