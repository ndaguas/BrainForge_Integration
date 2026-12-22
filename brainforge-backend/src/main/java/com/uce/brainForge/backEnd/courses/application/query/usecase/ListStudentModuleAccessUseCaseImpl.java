package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.courses.application.query.dto.StudentModuleAccessView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListStudentModuleAccessUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.ModuleAccessReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListStudentModuleAccessUseCaseImpl implements ListStudentModuleAccessUseCase {

    private final ModuleAccessReadPort moduleAccessReadPort;

    public ListStudentModuleAccessUseCaseImpl(ModuleAccessReadPort moduleAccessReadPort) {
        this.moduleAccessReadPort = moduleAccessReadPort;
    }

    @Override
    public List<StudentModuleAccessView> execute(UUID studentId, UUID courseId) {
        return moduleAccessReadPort.findStudentModuleAccess(studentId, courseId);
    }
}
