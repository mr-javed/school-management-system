package com.school.backend.common.export;

import com.school.backend.common.exception.BusinessRuleException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ReportExporterRegistry {

    private final Map<String, ReportExporter> exporters;

    public ReportExporterRegistry(List<ReportExporter> discovered) {
        Map<String, ReportExporter> map = new LinkedHashMap<>();
        for (ReportExporter exporter : discovered) {
            String key = normalize(exporter.format());
            if (map.containsKey(key)) {
                throw new IllegalStateException("Duplicate ReportExporter format: " + key);
            }
            map.put(key, exporter);
        }
        this.exporters = Map.copyOf(map);
    }

    public ReportExporter get(String format) {
        if (format == null || format.isBlank()) {
            throw new BusinessRuleException("Export format is required");
        }
        ReportExporter exporter = exporters.get(normalize(format));
        if (exporter == null) {
            throw new BusinessRuleException("Unsupported export format: " + format);
        }
        return exporter;
    }

    public List<String> availableFormats() {
        return exporters.keySet().stream().sorted().toList();
    }

    private String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }
}