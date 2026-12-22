package com.uce.brainForge.backEnd.analytics.application.query.port.out;

import java.util.List;
import java.util.Map;

public interface PdfReportGeneratorPort {
    byte[] generateTableReport(String title,
                               String subtitle,
                               Map<String, String> metadata,
                               List<String> headers,
                               List<List<String>> rows);
}
