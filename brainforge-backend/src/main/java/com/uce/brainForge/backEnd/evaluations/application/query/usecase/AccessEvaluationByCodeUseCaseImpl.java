package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.AccessEvaluationByCodeUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationAccessCheckReadPort;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Transactional(readOnly = true)
public class AccessEvaluationByCodeUseCaseImpl implements AccessEvaluationByCodeUseCase {

    private final EvaluationReadPort evaluationReadPort;
    private final EvaluationAccessCheckReadPort accessCheckReadPort;

    public AccessEvaluationByCodeUseCaseImpl(EvaluationReadPort evaluationReadPort,
                                             EvaluationAccessCheckReadPort accessCheckReadPort) {
        this.evaluationReadPort = evaluationReadPort;
        this.accessCheckReadPort = accessCheckReadPort;
    }

    @Override
    public StudentEvaluationView execute(String code, String accessCode, String pinCode, UUID studentId) {
        if (code == null || code.isBlank()) {
            throw new BusinessRuleException("EVALUATION_CODE_REQUIRED", "Evaluation code is required");
        }
        EvaluationView eval = evaluationReadPort.findEvaluationByCode(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_NOT_FOUND", "Evaluation not found with code: " + code));
        EvaluationsQuerySupport.validateStudentCanView(evaluationReadPort, accessCheckReadPort, eval, studentId);
        if (eval.closingDate() != null && OffsetDateTime.now(ZoneOffset.UTC).isAfter(eval.closingDate())) {
            throw new BusinessRuleException("EVALUATION_CLOSED", "Evaluation closing date has passed");
        }
        if (eval.requireAccessCode() && (eval.accessCode() == null || accessCode == null
                || !eval.accessCode().equals(accessCode.trim()))) {
            throw new ForbiddenException("INVALID_ACCESS_CODE", "Invalid evaluation access code");
        }
        if (eval.pinCode() != null && !eval.pinCode().isBlank()
                && (pinCode == null || !eval.pinCode().equals(pinCode.trim()))) {
            throw new ForbiddenException("INVALID_PIN_CODE", "Invalid evaluation PIN code");
        }
        return EvaluationsQuerySupport.toSanitizedStudentView(eval);
    }
}
