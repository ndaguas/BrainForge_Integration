package com.uce.brainForge.backEnd.learning.infrastructure.out.adapter;

import com.uce.brainForge.backEnd.aimodels.application.query.port.in.CheckAiModelExistsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckCourseModuleExistsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckModuleEnabledForStudentUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.CheckUserExistsUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningAccessCheckReadPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class LearningExternalReferenceAdapter implements LearningExternalReferencePort, LearningAccessCheckReadPort {

    private final CheckCourseModuleExistsUseCase checkCourseModuleExistsUseCase;
    private final CheckModuleEnabledForStudentUseCase checkModuleEnabledForStudentUseCase;
    private final CheckAiModelExistsUseCase checkAiModelExistsUseCase;
    private final CheckUserExistsUseCase checkUserExistsUseCase;

    public LearningExternalReferenceAdapter(CheckCourseModuleExistsUseCase checkCourseModuleExistsUseCase,
                                            CheckModuleEnabledForStudentUseCase checkModuleEnabledForStudentUseCase,
                                            CheckAiModelExistsUseCase checkAiModelExistsUseCase,
                                            CheckUserExistsUseCase checkUserExistsUseCase) {
        this.checkCourseModuleExistsUseCase = checkCourseModuleExistsUseCase;
        this.checkModuleEnabledForStudentUseCase = checkModuleEnabledForStudentUseCase;
        this.checkAiModelExistsUseCase = checkAiModelExistsUseCase;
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
    public boolean aiModelExists(UUID aiModelId) {
        return checkAiModelExistsUseCase.execute(aiModelId);
    }

    @Override
    public boolean userExists(UUID userId) {
        return checkUserExistsUseCase.execute(userId);
    }
}
