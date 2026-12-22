package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.util.UUID;

public interface GenerateStudentAcademicPdfReportUseCase {
    ReportDocument execute(UUID courseId, UUID studentId, AuthenticatedUser requester);
}
