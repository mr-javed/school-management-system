package com.school.backend.features.timetable.service;

import com.school.backend.features.timetable.dto.TimetableDtos.EntryRequest;
import com.school.backend.features.timetable.dto.TimetableDtos.SlotRequest;
import com.school.backend.features.timetable.dto.TimetableDtos.SubstituteRequest;
import com.school.backend.features.timetable.entity.PeriodSlot;
import com.school.backend.features.timetable.entity.SubstituteAllocation;
import com.school.backend.features.timetable.entity.TimetableEntry;
import java.time.LocalDate;
import java.util.List;

public interface TimetableService {

    List<PeriodSlot> listSlots();

    PeriodSlot createSlot(SlotRequest req);

    void deleteSlot(Long id);

    List<TimetableEntry> listEntries(Long classId, Long teacherId);

    TimetableEntry createEntry(EntryRequest req);

    TimetableEntry updateEntry(Long id, EntryRequest req);

    void deleteEntry(Long id);

    SubstituteAllocation assignSubstitute(SubstituteRequest req);

    List<SubstituteAllocation> listSubstitutes(LocalDate date);
}