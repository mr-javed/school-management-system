package com.school.backend.common.export.impl;

import com.school.backend.common.export.ExcelExportService;
import com.school.backend.common.export.ReportExporter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExcelReportExporter implements ReportExporter {

    private final ExcelExportService excelExportService;

    @Override
    public String format() {
        return "XLSX";
    }

    @Override
    public String contentType() {
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }

    @Override
    public String fileExtension() {
        return ".xlsx";
    }

    @Override
    public byte[] export(String title, List<String> headers, List<List<String>> rows) {
        return excelExportService.exportToXlsx(title, headers, rows);
    }
}