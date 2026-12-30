package com.school.backend.features.timetable.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.timetable.dto.TimetableDtos.EntryRequest;
import com.school.backend.features.timetable.dto.TimetableDtos.SlotRequest;
import com.school.backend.features.timetable.dto.TimetableDtos.SubstituteRequest;
import com.school.backend.features.timetable.entity.PeriodSlot;
import com.school.backend.features.timetable.entity.SubstituteAllocation;
import com.school.backend.features.timetable.entity.TimetableEntry;
import com.school.backend.features.timetable.service.TimetableService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/timetable")
@RequiredArgsConstructor
public class TimetableController {

    private final TimetableService timetableService;

    @GetMapping("/slots")
    public ApiResponse<List<PeriodSlot>> listSlots() {
        return ApiResponse.ok(timetableService.listSlots());
    }

    @PostMapping("/slots")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<PeriodSlot> createSlot(@Valid @RequestBody SlotRequest request) {
        return ApiResponse.ok("Period slot created", timetableService.createSlot(request));
    }

    @DeleteMapping("/slots/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Void> deleteSlot(@PathVariable Long id) {
        timetableService.deleteSlot(id);
        return ApiResponse.ok("Period slot deleted", null);
    }

    @GetMapping("/entries")
    public ApiResponse<List<TimetableEntry>> listEntries(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long teacherId) {
        return ApiResponse.ok(timetableService.listEntries(classId, teacherId));
    }

    @PostMapping("/entries")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<TimetableEntry> createEntry(@Valid @RequestBody EntryRequest request) {
        return ApiResponse.ok("Timetable entry created", timetableService.createEntry(request));
    }

    @PutMapping("/entries/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<TimetableEntry> updateEntry(
            @PathVariable Long id, @Valid @RequestBody EntryRequest request) {
        return ApiResponse.ok("Timetable entry updated", timetableService.updateEntry(id, request));
    }

    @DeleteMapping("/entries/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<Void> deleteEntry(@PathVariable Long id) {
        timetableService.deleteEntry(id);
        return ApiResponse.ok("Timetable entry deleted", null);
    }

    @PostMapping("/substitutes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<SubstituteAllocation> assignSubstitute(
            @Valid @RequestBody SubstituteRequest request) {
        return ApiResponse.ok(
                "Substitute assigned", timetableService.assignSubstitute(request));
    }

    @GetMapping("/substitutes")
    public ApiResponse<List<SubstituteAllocation>> listSubstitutes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate date) {
        return ApiResponse.ok(timetableService.listSubstitutes(date));
    }
}