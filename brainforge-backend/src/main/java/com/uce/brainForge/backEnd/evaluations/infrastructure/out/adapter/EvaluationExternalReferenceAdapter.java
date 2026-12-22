package com.uce.brainForge.backEnd.evaluations.infrastructure.out.adapter;

import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckCourseModuleExistsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckModuleEnabledForStudentUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationExternalReferencePort;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationAccessCheckReadPort;
import com.uce.brainForge.backEnd.identity.application.query.port.in.CheckUserExistsUseCase;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EvaluationExternalReferenceAdapter implements EvaluationExternalReferencePort, EvaluationAccessCheckReadPort {

    private final CheckCourseModuleExistsUseCase checkCourseModuleExistsUseCase;
    private final CheckModuleEnabledForStudentUseCase checkModuleEnabledForStudentUseCase;
    private final CheckUserExistsUseCase checkUserExistsUseCase;

    public EvaluationExternalReferenceAdapter(CheckCourseModuleExistsUseCase checkCourseModuleExistsUseCase,
                                              CheckModuleEnabledForStudentUseCase checkModuleEnabledForStudentUseCase,
                                              CheckUserExistsUseCase checkUserExistsUseCase) {
        this.checkCourseModuleExistsUseCase = checkCourseModuleExistsUseCase;
        this.checkModuleEnabledForStudentUseCase = checkModuleEnabledForStudentUseCase;
        this.checkUserExistsUseCase = checkUserExistsUseCase;
    }

    @Override
    public boolean moduleExists(UUID moduleId) {
        return checkCourseModuleExistsUseCase.execute(moduleId);
    }

    @Override
    public boolean isModuleEnabledForStudent(UUID moduleId, UUID studentId) {
        return checkModuleEnabledForStudentUseCase.execute(moduleId, studentId);
    }

    @Override
    public boolean userExists(UUID userId) {
        return checkUserExistsUseCase.execute(userId);
    }
}
