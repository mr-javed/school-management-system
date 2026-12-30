package com.school.backend.features.timetable.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.timetable.dto.TimetableDtos.EntryRequest;
import com.school.backend.features.timetable.dto.TimetableDtos.SlotRequest;
import com.school.backend.features.timetable.dto.TimetableDtos.SubstituteRequest;
import com.school.backend.features.timetable.entity.PeriodSlot;
import com.school.backend.features.timetable.entity.SubstituteAllocation;
import com.school.backend.features.timetable.entity.TimetableEntry;
import com.school.backend.features.timetable.repository.PeriodSlotRepository;
import com.school.backend.features.timetable.repository.SubstituteAllocationRepository;
import com.school.backend.features.timetable.repository.TimetableEntryRepository;
import com.school.backend.features.timetable.service.TimetableService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TimetableServiceImpl implements TimetableService {

    private final PeriodSlotRepository slotRepository;
    private final TimetableEntryRepository entryRepository;
    private final SubstituteAllocationRepository substituteRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PeriodSlot> listSlots() {
        return slotRepository.findAllByOrderBySlotOrderAsc();
    }

    @Override
    @Transactional
    public PeriodSlot createSlot(SlotRequest req) {
        return slotRepository.save(PeriodSlot.builder()
                .name(req.getName().trim())
                .slotOrder(req.getSlotOrder() != null ? req.getSlotOrder() : 1)
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .breakSlot(Boolean.TRUE.equals(req.getBreakSlot()))
                .build());
    }

    @Override
    @Transactional
    public void deleteSlot(Long id) {
        PeriodSlot slot = slotRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Period slot not found: " + id));
        slotRepository.delete(slot);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimetableEntry> listEntries(Long classId, Long teacherId) {
        if (classId != null) {
            return entryRepository.findByClassId(classId);
        }
        if (teacherId != null) {
            return entryRepository.findByTeacherId(teacherId);
        }
        return entryRepository.findAll();
    }

    @Override
    @Transactional
    public TimetableEntry createEntry(EntryRequest req) {
        return entryRepository.save(TimetableEntry.builder()
                .classId(req.getClassId())
                .sectionId(req.getSectionId())
                .dayOfWeek(req.getDayOfWeek())
                .periodSlotId(req.getPeriodSlotId())
                .subjectId(req.getSubjectId())
                .subjectName(req.getSubjectName())
                .teacherId(req.getTeacherId())
                .teacherName(req.getTeacherName())
                .roomNumber(req.getRoomNumber())
                .build());
    }

    @Override
    @Transactional
    public TimetableEntry updateEntry(Long id, EntryRequest req) {
        TimetableEntry entry = entryRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable entry not found: " + id));
        if (req.getClassId() != null) entry.setClassId(req.getClassId());
        if (req.getSectionId() != null) entry.setSectionId(req.getSectionId());
        if (req.getDayOfWeek() != null) entry.setDayOfWeek(req.getDayOfWeek());
        if (req.getPeriodSlotId() != null) entry.setPeriodSlotId(req.getPeriodSlotId());
        if (req.getSubjectId() != null) entry.setSubjectId(req.getSubjectId());
        if (req.getSubjectName() != null) entry.setSubjectName(req.getSubjectName());
        if (req.getTeacherId() != null) entry.setTeacherId(req.getTeacherId());
        if (req.getTeacherName() != null) entry.setTeacherName(req.getTeacherName());
        if (req.getRoomNumber() != null) entry.setRoomNumber(req.getRoomNumber());
        return entryRepository.save(entry);
    }

    @Override
    @Transactional
    public void deleteEntry(Long id) {
        TimetableEntry entry = entryRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable entry not found: " + id));
        entryRepository.delete(entry);
    }

    @Override
    @Transactional
    public SubstituteAllocation assignSubstitute(SubstituteRequest req) {
        TimetableEntry entry = entryRepository
                .findById(req.getTimetableEntryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Timetable entry not found: " + req.getTimetableEntryId()));

        Long origTeacher = req.getOriginalTeacherId() != null
                ? req.getOriginalTeacherId()
                : entry.getTeacherId();

        return substituteRepository.save(SubstituteAllocation.builder()
                .timetableEntryId(entry.getId())
                .allocationDate(req.getAllocationDate())
                .originalTeacherId(origTeacher)
                .substituteTeacherId(req.getSubstituteTeacherId())
                .substituteTeacherName(req.getSubstituteTeacherName())
                .remarks(req.getRemarks())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubstituteAllocation> listSubstitutes(LocalDate date) {
        return date != null
                ? substituteRepository.findByAllocationDate(date)
                : substituteRepository.findAll();
    }
}