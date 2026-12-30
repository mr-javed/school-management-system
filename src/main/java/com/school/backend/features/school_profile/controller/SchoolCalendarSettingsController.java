package com.school.backend.features.school_profile.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.school_profile.entity.SchoolHoliday;
import com.school.backend.features.school_profile.entity.SchoolSetting;
import com.school.backend.features.school_profile.repository.SchoolHolidayRepository;
import com.school.backend.features.school_profile.repository.SchoolSettingRepository;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/v1/school")
@RequiredArgsConstructor
public class SchoolCalendarSettingsController {

    private final SchoolHolidayRepository holidayRepository;
    private final SchoolSettingRepository settingRepository;

    @GetMapping("/holidays")
    public ApiResponse<List<SchoolHoliday>> listHolidays(@RequestParam(required = false) Long branchId) {
        return ApiResponse.ok(branchId != null
                ? holidayRepository.findByBranchIdOrderByStartDateAsc(branchId)
                : holidayRepository.findAllByOrderByStartDateAsc());
    }

    @PostMapping("/holidays")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<SchoolHoliday> createHoliday(@Valid @RequestBody SchoolHoliday holiday) {
        return ApiResponse.ok("Holiday added", holidayRepository.save(holiday));
    }

    @DeleteMapping("/holidays/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Void> deleteHoliday(@PathVariable Long id) {
        holidayRepository.deleteById(id);
        return ApiResponse.ok("Holiday removed", null);
    }

    @GetMapping("/settings")
    public ApiResponse<List<SchoolSetting>> listSettings(@RequestParam(required = false) String category) {
        return ApiResponse.ok(category != null
                ? settingRepository.findByCategoryIgnoreCase(category)
                : settingRepository.findAll());
    }

    @PutMapping("/settings/{key}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<SchoolSetting> upsertSetting(
            @PathVariable String key,
            @RequestBody SchoolSetting payload) {
        SchoolSetting setting = settingRepository.findBySettingKeyIgnoreCase(key)
                .orElseGet(() -> SchoolSetting.builder().settingKey(key.trim().toUpperCase()).build());
        setting.setSettingValue(payload.getSettingValue());
        if (payload.getCategory() != null) {
            setting.setCategory(payload.getCategory());
        }
        if (payload.getBranchId() != null) {
            setting.setBranchId(payload.getBranchId());
        }
        if (payload.getDescription() != null) {
            setting.setDescription(payload.getDescription());
        }
        return ApiResponse.ok("Setting saved", settingRepository.save(setting));
    }

    @GetMapping("/settings/{key}")
    public ApiResponse<SchoolSetting> getSetting(@PathVariable String key) {
        SchoolSetting setting = settingRepository.findBySettingKeyIgnoreCase(key)
                .orElseThrow(() -> new ResourceNotFoundException("Setting not found: " + key));
        return ApiResponse.ok(setting);
    }
}