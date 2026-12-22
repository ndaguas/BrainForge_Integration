package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.common.shared.UserRole;

public interface GenerateUsersExcelReportUseCase {
    ReportDocument execute(String query, UserRole role, Boolean active);
}
