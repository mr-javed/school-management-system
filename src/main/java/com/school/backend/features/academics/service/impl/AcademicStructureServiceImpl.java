package com.school.backend.features.academics.service.impl;

import com.school.backend.common.exception.DuplicateResourceException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.academics.dto.AcademicDtos.AcademicYearRequest;
import com.school.backend.features.academics.dto.AcademicDtos.ClassRequest;
import com.school.backend.features.academics.dto.AcademicDtos.SectionRequest;
import com.school.backend.features.academics.dto.AcademicDtos.SectionView;
import com.school.backend.features.academics.dto.AcademicDtos.SubjectMappingRequest;
import com.school.backend.features.academics.dto.AcademicDtos.SubjectMappingView;
import com.school.backend.features.academics.dto.AcademicDtos.SubjectRequest;
import com.school.backend.features.academics.entity.AcademicYear;
import com.school.backend.features.academics.entity.ClassSubjectMapping;
import com.school.backend.features.academics.entity.SchoolClass;
import com.school.backend.features.academics.entity.Section;
import com.school.backend.features.academics.entity.Subject;
import com.school.backend.features.academics.repository.AcademicYearRepository;
import com.school.backend.features.academics.repository.ClassSubjectMappingRepository;
import com.school.backend.features.academics.repository.SchoolClassRepository;
import com.school.backend.features.academics.repository.SectionRepository;
import com.school.backend.features.academics.repository.SubjectRepository;
import com.school.backend.features.academics.service.AcademicStructureService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AcademicStructureServiceImpl implements AcademicStructureService {

    private final AcademicYearRepository academicYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SectionRepository sectionRepository;
    private final SubjectRepository subjectRepository;
    private final ClassSubjectMappingRepository mappingRepository;

    // --- Academic Years ---

    @Override
    @Transactional(readOnly = true)
    public List<AcademicYear> listYears() {
        return academicYearRepository.findAllByOrderByStartDateDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public AcademicYear getCurrentYear() {
        return academicYearRepository
                .findByCurrentYearTrue()
                .orElseGet(() -> academicYearRepository.findAll().stream().findFirst().orElse(null));
    }

    @Override
    @Transactional
    public AcademicYear createYear(AcademicYearRequest req) {
        if (academicYearRepository.existsByNameIgnoreCase(req.getName().trim())) {
            throw new DuplicateResourceException("Academic year already exists: " + req.getName());
        }
        if (Boolean.TRUE.equals(req.getCurrentYear())) {
            unsetCurrentYears();
        }
        AcademicYear year = AcademicYear.builder()
                .name(req.getName().trim())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .currentYear(Boolean.TRUE.equals(req.getCurrentYear()))
                .active(req.getActive() == null || req.getActive())
                .build();
        return academicYearRepository.save(year);
    }

    @Override
    @Transactional
    public AcademicYear updateYear(Long id, AcademicYearRequest req) {
        AcademicYear year = academicYearRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found: " + id));
        if (Boolean.TRUE.equals(req.getCurrentYear())) {
            unsetCurrentYears();
        }
        year.setName(req.getName().trim());
        year.setStartDate(req.getStartDate());
        year.setEndDate(req.getEndDate());
        if (req.getCurrentYear() != null) {
            year.setCurrentYear(req.getCurrentYear());
        }
        if (req.getActive() != null) {
            year.setActive(req.getActive());
        }
        return academicYearRepository.save(year);
    }

    @Override
    @Transactional
    public AcademicYear activateYear(Long id) {
        AcademicYear year = academicYearRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found: " + id));
        unsetCurrentYears();
        year.setCurrentYear(true);
        year.setActive(true);
        return academicYearRepository.save(year);
    }

    @Override
    @Transactional
    public void deleteYear(Long id) {
        AcademicYear year = academicYearRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found: " + id));
        academicYearRepository.delete(year);
    }

    private void unsetCurrentYears() {
        academicYearRepository.findAll().forEach(y -> {
            if (y.isCurrentYear()) {
                y.setCurrentYear(false);
                academicYearRepository.save(y);
            }
        });
    }

    // --- Classes ---

    @Override
    @Transactional(readOnly = true)
    public List<SchoolClass> listClasses() {
        return schoolClassRepository.findAllByOrderByDisplayOrderAscNameAsc();
    }

    @Override
    @Transactional
    public SchoolClass createClass(ClassRequest req) {
        if (schoolClassRepository.existsByCodeIgnoreCase(req.getCode().trim())
                || schoolClassRepository.existsByNameIgnoreCase(req.getName().trim())) {
            throw new DuplicateResourceException("Class already exists: " + req.getName());
        }
        SchoolClass cls = SchoolClass.builder()
                .name(req.getName().trim())
                .code(req.getCode().trim().toUpperCase())
                .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 1)
                .stream(req.getStream())
                .description(req.getDescription())
                .active(req.getActive() == null || req.getActive())
                .build();
        return schoolClassRepository.save(cls);
    }

    @Override
    @Transactional
    public SchoolClass updateClass(Long id, ClassRequest req) {
        SchoolClass cls = schoolClassRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + id));
        cls.setName(req.getName().trim());
        cls.setCode(req.getCode().trim().toUpperCase());
        if (req.getDisplayOrder() != null) {
            cls.setDisplayOrder(req.getDisplayOrder());
        }
        cls.setStream(req.getStream());
        cls.setDescription(req.getDescription());
        if (req.getActive() != null) {
            cls.setActive(req.getActive());
        }
        return schoolClassRepository.save(cls);
    }

    @Override
    @Transactional
    public void deleteClass(Long id) {
        SchoolClass cls = schoolClassRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + id));
        schoolClassRepository.delete(cls);
    }

    // --- Sections ---

    @Override
    @Transactional(readOnly = true)
    public List<SectionView> listSections(Long classId) {
        List<Section> sections =
                (classId != null)
                        ? sectionRepository.findBySchoolClassId(classId)
                        : sectionRepository.findAll();
        return sections.stream().map(SectionView::from).toList();
    }

    @Override
    @Transactional
    public SectionView createSection(SectionRequest req) {
        SchoolClass cls = schoolClassRepository
                .findById(req.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + req.getClassId()));
        if (sectionRepository.existsBySchoolClassIdAndNameIgnoreCase(cls.getId(), req.getName().trim())) {
            throw new DuplicateResourceException(
                    "Section " + req.getName() + " already exists in class " + cls.getName());
        }
        Section section = Section.builder()
                .schoolClass(cls)
                .name(req.getName().trim().toUpperCase())
                .capacity(req.getCapacity() != null ? req.getCapacity() : 40)
                .roomNumber(req.getRoomNumber())
                .classTeacherId(req.getClassTeacherId())
                .active(req.getActive() == null || req.getActive())
                .build();
        return SectionView.from(sectionRepository.save(section));
    }

    @Override
    @Transactional
    public SectionView updateSection(Long id, SectionRequest req) {
        Section section = sectionRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found: " + id));
        if (req.getClassId() != null) {
            SchoolClass cls = schoolClassRepository
                    .findById(req.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + req.getClassId()));
            section.setSchoolClass(cls);
        }
        section.setName(req.getName().trim().toUpperCase());
        if (req.getCapacity() != null) {
            section.setCapacity(req.getCapacity());
        }
        section.setRoomNumber(req.getRoomNumber());
        section.setClassTeacherId(req.getClassTeacherId());
        if (req.getActive() != null) {
            section.setActive(req.getActive());
        }
        return SectionView.from(sectionRepository.save(section));
    }

    @Override
    @Transactional
    public void deleteSection(Long id) {
        Section section = sectionRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found: " + id));
        sectionRepository.delete(section);
    }

    // --- Subjects ---

    @Override
    @Transactional(readOnly = true)
    public List<Subject> listSubjects() {
        return subjectRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional
    public Subject createSubject(SubjectRequest req) {
        if (subjectRepository.existsByCodeIgnoreCase(req.getCode().trim())
                || subjectRepository.existsByNameIgnoreCase(req.getName().trim())) {
            throw new DuplicateResourceException("Subject already exists: " + req.getName());
        }
        Subject subject = Subject.builder()
                .name(req.getName().trim())
                .code(req.getCode().trim().toUpperCase())
                .subjectType(req.getSubjectType() != null ? req.getSubjectType() : "CORE")
                .maxMarks(req.getMaxMarks() != null ? req.getMaxMarks() : 100)
                .passMarks(req.getPassMarks() != null ? req.getPassMarks() : 33)
                .description(req.getDescription())
                .active(req.getActive() == null || req.getActive())
                .build();
        return subjectRepository.save(subject);
    }

    @Override
    @Transactional
    public Subject updateSubject(Long id, SubjectRequest req) {
        Subject subject = subjectRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + id));
        subject.setName(req.getName().trim());
        subject.setCode(req.getCode().trim().toUpperCase());
        if (req.getSubjectType() != null) {
            subject.setSubjectType(req.getSubjectType());
        }
        if (req.getMaxMarks() != null) {
            subject.setMaxMarks(req.getMaxMarks());
        }
        if (req.getPassMarks() != null) {
            subject.setPassMarks(req.getPassMarks());
        }
        subject.setDescription(req.getDescription());
        if (req.getActive() != null) {
            subject.setActive(req.getActive());
        }
        return subjectRepository.save(subject);
    }

    @Override
    @Transactional
    public void deleteSubject(Long id) {
        Subject subject = subjectRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + id));
        subjectRepository.delete(subject);
    }

    // --- Subject Mappings ---

    @Override
    @Transactional(readOnly = true)
    public List<SubjectMappingView> listMappings(Long classId) {
        List<ClassSubjectMapping> list =
                (classId != null)
                        ? mappingRepository.findBySchoolClassId(classId)
                        : mappingRepository.findAll();
        return list.stream().map(SubjectMappingView::from).toList();
    }

    @Override
    @Transactional
    public SubjectMappingView createMapping(SubjectMappingRequest req) {
        SchoolClass cls = schoolClassRepository
                .findById(req.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + req.getClassId()));
        Subject subject = subjectRepository
                .findById(req.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + req.getSubjectId()));
        Section section =
                req.getSectionId() != null
                        ? sectionRepository
                                .findById(req.getSectionId())
                                .orElseThrow(() -> new ResourceNotFoundException("Section not found: " + req.getSectionId()))
                        : null;
        AcademicYear year =
                req.getAcademicYearId() != null
                        ? academicYearRepository
                                .findById(req.getAcademicYearId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                        "Academic year not found: " + req.getAcademicYearId()))
                        : getCurrentYear();

        ClassSubjectMapping mapping = ClassSubjectMapping.builder()
                .schoolClass(cls)
                .section(section)
                .subject(subject)
                .academicYear(year)
                .teacherId(req.getTeacherId())
                .weeklyPeriods(req.getWeeklyPeriods() != null ? req.getWeeklyPeriods() : 5)
                .build();

        return SubjectMappingView.from(mappingRepository.save(mapping));
    }

    @Override
    @Transactional
    public void deleteMapping(Long id) {
        ClassSubjectMapping mapping = mappingRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mapping not found: " + id));
        mappingRepository.delete(mapping);
    }
}