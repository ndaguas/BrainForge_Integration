package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;

import java.util.UUID;

public interface GenerateUniversityCoursesResultsExcelReportUseCase {
    ReportDocument execute(UUID institutionId, UUID academicPeriodId, String query, Boolean active);
}
