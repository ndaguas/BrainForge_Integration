package com.uce.brainForge.backEnd.courses.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.ModuleStudentStatusView;
import com.uce.brainForge.backEnd.courses.application.query.dto.StudentModuleAccessView;

import java.util.List;
import java.util.UUID;

public interface ModuleAccessReadPort {
    boolean isModuleEnabledForStudent(UUID moduleId, UUID studentId);

    List<StudentModuleAccessView> findStudentModuleAccess(UUID studentId, UUID courseId);

    PageResult<ModuleStudentStatusView> findModuleStudentStatuses(UUID courseId, UUID moduleId, PageQuery pageQuery);
}
