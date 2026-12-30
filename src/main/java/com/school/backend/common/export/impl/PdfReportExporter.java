package com.school.backend.common.export.impl;

import com.school.backend.common.export.PdfGeneratorService;
import com.school.backend.common.export.ReportExporter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PdfReportExporter implements ReportExporter {

    private final PdfGeneratorService pdfGeneratorService;

    @Override
    public String format() {
        return "PDF";
    }

    @Override
    public String contentType() {
        return "application/pdf";
    }

    @Override
    public String fileExtension() {
        return ".pdf";
    }

    @Override
    public byte[] export(String title, List<String> headers, List<List<String>> rows) {
        return pdfGeneratorService.generateTablePdf(title, headers, rows);
    }
}