package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckModuleEnabledForStudentUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.ModuleAccessReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class CheckModuleEnabledForStudentUseCaseImpl implements CheckModuleEnabledForStudentUseCase {

    private final ModuleAccessReadPort moduleAccessReadPort;

    public CheckModuleEnabledForStudentUseCaseImpl(ModuleAccessReadPort moduleAccessReadPort) {
        this.moduleAccessReadPort = moduleAccessReadPort;
    }

    @Override
    public boolean execute(UUID moduleId, UUID studentId) {
        return moduleId != null && studentId != null && moduleAccessReadPort.isModuleEnabledForStudent(moduleId, studentId);
    }
}
