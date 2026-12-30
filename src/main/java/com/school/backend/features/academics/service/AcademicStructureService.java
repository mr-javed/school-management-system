package com.school.backend.features.academics.service;

import com.school.backend.features.academics.dto.AcademicDtos.AcademicYearRequest;
import com.school.backend.features.academics.dto.AcademicDtos.ClassRequest;
import com.school.backend.features.academics.dto.AcademicDtos.SectionRequest;
import com.school.backend.features.academics.dto.AcademicDtos.SectionView;
import com.school.backend.features.academics.dto.AcademicDtos.SubjectMappingRequest;
import com.school.backend.features.academics.dto.AcademicDtos.SubjectMappingView;
import com.school.backend.features.academics.dto.AcademicDtos.SubjectRequest;
import com.school.backend.features.academics.entity.AcademicYear;
import com.school.backend.features.academics.entity.SchoolClass;
import com.school.backend.features.academics.entity.Subject;
import java.util.List;

public interface AcademicStructureService {

    List<AcademicYear> listYears();

    AcademicYear getCurrentYear();

    AcademicYear createYear(AcademicYearRequest req);

    AcademicYear updateYear(Long id, AcademicYearRequest req);

    AcademicYear activateYear(Long id);

    void deleteYear(Long id);

    List<SchoolClass> listClasses();

    SchoolClass createClass(ClassRequest req);

    SchoolClass updateClass(Long id, ClassRequest req);

    void deleteClass(Long id);

    List<SectionView> listSections(Long classId);

    SectionView createSection(SectionRequest req);

    SectionView updateSection(Long id, SectionRequest req);

    void deleteSection(Long id);

    List<Subject> listSubjects();

    Subject createSubject(SubjectRequest req);

    Subject updateSubject(Long id, SubjectRequest req);

    void deleteSubject(Long id);

    List<SubjectMappingView> listMappings(Long classId);

    SubjectMappingView createMapping(SubjectMappingRequest req);

    void deleteMapping(Long id);
}