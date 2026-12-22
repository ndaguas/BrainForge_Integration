package com.uce.brainForge.backEnd.courses.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.ModuleStudentStatusView;

import java.util.UUID;

public interface ListModuleStudentStatusesUseCase {
    PageResult<ModuleStudentStatusView> execute(UUID courseId,
                                                UUID moduleId,
                                                AuthenticatedUser requester,
                                                PageQuery pageQuery);
}
