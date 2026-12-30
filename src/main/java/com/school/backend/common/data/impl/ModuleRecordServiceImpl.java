package com.school.backend.common.data.impl;

import com.school.backend.common.data.ModuleRecord;
import com.school.backend.common.data.ModuleRecordRepository;
import com.school.backend.common.data.ModuleRecordService;
import com.school.backend.common.dto.PageResponse;
import com.school.backend.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ModuleRecordServiceImpl implements ModuleRecordService {

    private final ModuleRecordRepository moduleRecordRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RecordView> list(String moduleKey, Pageable pageable) {
        Page<ModuleRecord> page = (moduleKey != null && !moduleKey.isBlank())
                ? moduleRecordRepository.findByModuleKeyIgnoreCase(moduleKey.trim(), pageable)
                : moduleRecordRepository.findAll(pageable);
        return PageResponse.from(page.map(RecordView::from));
    }

    @Override
    @Transactional(readOnly = true)
    public RecordView get(String moduleKey, Long id) {
        ModuleRecord record = findRecord(moduleKey, id);
        return RecordView.from(record);
    }

    @Override
    @Transactional
    public RecordView create(
            String moduleKey, String recordCode, String title, String status, String payloadJson) {
        ModuleRecord saved = moduleRecordRepository.save(ModuleRecord.builder()
                .moduleKey(moduleKey.trim().toLowerCase())
                .recordCode(recordCode)
                .title(title)
                .status(status != null ? status : "ACTIVE")
                .payloadJson(payloadJson)
                .build());
        return RecordView.from(saved);
    }

    @Override
    @Transactional
    public RecordView update(
            String moduleKey, Long id, String recordCode, String title, String status, String payloadJson) {
        ModuleRecord record = findRecord(moduleKey, id);
        if (recordCode != null) {
            record.setRecordCode(recordCode);
        }
        if (title != null && !title.isBlank()) {
            record.setTitle(title);
        }
        if (status != null) {
            record.setStatus(status);
        }
        if (payloadJson != null) {
            record.setPayloadJson(payloadJson);
        }
        return RecordView.from(moduleRecordRepository.save(record));
    }

    @Override
    @Transactional
    public void delete(String moduleKey, Long id) {
        ModuleRecord record = findRecord(moduleKey, id);
        moduleRecordRepository.delete(record);
    }

    private ModuleRecord findRecord(String moduleKey, Long id) {
        if (moduleKey != null && !moduleKey.isBlank()) {
            return moduleRecordRepository
                    .findByIdAndModuleKeyIgnoreCase(id, moduleKey.trim())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Module record not found for module " + moduleKey + " with id " + id));
        }
        return moduleRecordRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module record not found with id " + id));
    }
}