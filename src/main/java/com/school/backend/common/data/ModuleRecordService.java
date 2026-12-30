package com.school.backend.common.data;

import com.school.backend.common.dto.PageResponse;
import java.time.Instant;
import org.springframework.data.domain.Pageable;

public interface ModuleRecordService {

    record RecordView(
            Long id,
            String moduleKey,
            String recordCode,
            String title,
            String status,
            String payloadJson,
            Instant createdAt,
            Instant updatedAt) {

        public static RecordView from(ModuleRecord r) {
            return new RecordView(
                    r.getId(),
                    r.getModuleKey(),
                    r.getRecordCode(),
                    r.getTitle(),
                    r.getStatus(),
                    r.getPayloadJson(),
                    r.getCreatedAt(),
                    r.getUpdatedAt());
        }
    }

    PageResponse<RecordView> list(String moduleKey, Pageable pageable);

    RecordView get(String moduleKey, Long id);

    RecordView create(
            String moduleKey, String recordCode, String title, String status, String payloadJson);

    RecordView update(
            String moduleKey, Long id, String recordCode, String title, String status, String payloadJson);

    void delete(String moduleKey, Long id);
}