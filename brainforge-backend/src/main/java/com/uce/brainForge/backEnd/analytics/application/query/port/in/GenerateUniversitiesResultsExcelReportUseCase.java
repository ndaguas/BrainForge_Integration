package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;

public interface GenerateUniversitiesResultsExcelReportUseCase {
    ReportDocument execute(String query, Boolean active);
}
