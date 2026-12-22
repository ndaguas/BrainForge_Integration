package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.util.UUID;

public interface GenerateCourseStudentsExcelReportUseCase {
    ReportDocument execute(UUID courseId, String query, Boolean accessEnabled, AuthenticatedUser requester);
}
