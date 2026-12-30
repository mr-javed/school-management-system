package com.school.backend.features.students.service;

import com.school.backend.features.students.entity.StudentProfile;
import java.util.List;
import java.util.Map;

public interface ParentPortalService {

    List<StudentProfile> getMyChildren(String parentEmail);

    Map<String, Object> getChildOverview(String parentEmail, Long studentId);
}