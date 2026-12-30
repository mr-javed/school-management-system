package com.school.backend.common.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiMeta {
    @Builder.Default
    private Instant timestamp = Instant.now();
    private String path;
    private String requestId;
}