package com.school.backend.common.export;

import java.util.List;

public interface ReportExporter {

    String format(); // PDF, XLSX, CSV

    String contentType();

    String fileExtension();

    byte[] export(String title, List<String> headers, List<List<String>> rows);
}