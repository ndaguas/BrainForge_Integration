package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.util.UUID;

public interface GenerateActivityNotesExcelReportUseCase {
    ReportDocument execute(UUID activityId, UUID courseId, UUID studentId, String status, AuthenticatedUser requester);
}
