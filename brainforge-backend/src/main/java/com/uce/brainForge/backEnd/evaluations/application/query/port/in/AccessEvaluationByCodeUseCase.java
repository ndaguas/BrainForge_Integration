package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationView;

import java.util.UUID;

public interface AccessEvaluationByCodeUseCase {
    StudentEvaluationView execute(String code, String accessCode, String pinCode, UUID studentId);
}
