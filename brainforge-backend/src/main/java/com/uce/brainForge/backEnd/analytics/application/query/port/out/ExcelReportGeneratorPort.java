package com.uce.brainForge.backEnd.analytics.application.query.port.out;

import java.util.List;

public interface ExcelReportGeneratorPort {
    byte[] generateWorkbook(String sheetName, List<String> headers, List<List<Object>> rows);
}
