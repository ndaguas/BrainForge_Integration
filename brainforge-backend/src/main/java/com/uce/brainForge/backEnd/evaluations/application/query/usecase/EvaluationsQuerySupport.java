package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.StudentEvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationAccessCheckReadPort;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class EvaluationsQuerySupport {

    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "correctanswer", "correct_answer", "answer", "respuesta", "respuestacorrecta",
            "respuesta_correcta", "iscorrect", "is_correct", "justification", "justificacion",
            "explanation", "explicacion", "feedback", "solution", "solucion"
    );

    private EvaluationsQuerySupport() {
    }

    static EvaluationView findEvaluationOrThrow(EvaluationReadPort evaluationReadPort, UUID id) {
        return evaluationReadPort.findEvaluationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_NOT_FOUND", "Evaluation not found: " + id));
    }

    static void validateStudentCanView(EvaluationReadPort evaluationReadPort,
                                       EvaluationAccessCheckReadPort accessCheckReadPort,
                                       EvaluationView eval,
                                       UUID studentId) {
        if (!eval.active()) {
            throw new BusinessRuleException("EVALUATION_INACTIVE", "Evaluation is not active");
        }
        if (!accessCheckReadPort.isModuleEnabledForStudent(eval.moduleId(), studentId)) {
            throw new ForbiddenException("MODULE_ACCESS_DENIED", "You do not have active access to this module");
        }
        if (!isStudentAllowedForEvaluation(evaluationReadPort, eval.id(), studentId)) {
            throw new ForbiddenException("EVALUATION_NOT_ALLOWED", "You are not allowed to access this evaluation");
        }
    }

    static boolean isStudentAllowedForEvaluation(EvaluationReadPort evaluationReadPort,
                                                 UUID evaluationId,
                                                 UUID studentId) {
        return evaluationReadPort.countAllowedStudents(evaluationId) == 0
                || evaluationReadPort.isStudentAllowed(evaluationId, studentId);
    }

    static void ensureSelfOrStaff(UUID studentId, AuthenticatedUser requester) {
        if (requester.isStudent() && !requester.userId().equals(studentId)) {
            throw new ForbiddenException("ATTEMPT_FORBIDDEN", "Students can only view their own evaluation attempts");
        }
    }

    static StudentEvaluationView toSanitizedStudentView(EvaluationView eval) {
        return new StudentEvaluationView(
                eval.id(), eval.moduleId(), eval.title(), eval.instructions(),
                sanitizeQuestions(eval.questions()), eval.passingScore(), eval.lockLabels(),
                eval.active(), eval.maxAttempts(), eval.durationMinutes(), eval.revision(),
                eval.code(), eval.requireAccessCode(), eval.closingDate()
        );
    }

    static List<Map<String, Object>> sanitizeQuestions(List<Map<String, Object>> questions) {
        if (questions == null || questions.isEmpty()) {
            return List.of();
        }
        List<Map<String, Object>> result = new ArrayList<>(questions.size());
        for (Map<String, Object> q : questions) {
            result.add(sanitizeMap(q));
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> sanitizeMap(Map<String, Object> source) {
        if (source == null) {
            return Map.of();
        }
        Map<String, Object> clean = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            String keyLower = entry.getKey() != null ? entry.getKey().toLowerCase(Locale.ROOT) : "";
            if (SENSITIVE_KEYS.contains(keyLower)) {
                continue;
            }
            Object val = entry.getValue();
            if (val instanceof Map<?, ?> nestedMap) {
                clean.put(entry.getKey(), sanitizeMap((Map<String, Object>) nestedMap));
            } else if (val instanceof List<?> nestedList) {
                List<Object> cleanedList = new ArrayList<>(nestedList.size());
                for (Object item : nestedList) {
                    cleanedList.add(item instanceof Map<?, ?> m ? sanitizeMap((Map<String, Object>) m) : item);
                }
                clean.put(entry.getKey(), cleanedList);
            } else {
                clean.put(entry.getKey(), val);
            }
        }
        return clean;
    }
}
