package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseModuleView;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;
import com.uce.brainForge.backEnd.courses.application.query.dto.ModuleStudentStatusView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListModuleStudentStatusesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseModuleReadPort;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import com.uce.brainForge.backEnd.courses.application.query.port.out.ModuleAccessReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class ListModuleStudentStatusesUseCaseImpl implements ListModuleStudentStatusesUseCase {

    private final CourseReadPort courseReadPort;
    private final CourseModuleReadPort courseModuleReadPort;
    private final ModuleAccessReadPort moduleAccessReadPort;

    public ListModuleStudentStatusesUseCaseImpl(CourseReadPort courseReadPort,
                                                CourseModuleReadPort courseModuleReadPort,
                                                ModuleAccessReadPort moduleAccessReadPort) {
        this.courseReadPort = courseReadPort;
        this.courseModuleReadPort = courseModuleReadPort;
        this.moduleAccessReadPort = moduleAccessReadPort;
    }

    @Override
    public PageResult<ModuleStudentStatusView> execute(UUID courseId,
                                                       UUID moduleId,
                                                       AuthenticatedUser requester,
                                                       PageQuery pageQuery) {
        CourseView course = CoursesQuerySupport.findCourseOrThrow(courseReadPort, courseId);
        CoursesQuerySupport.ensureCanManage(course, requester);
        CourseModuleView module = courseModuleReadPort.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_MODULE_NOT_FOUND", "Course module not found: " + moduleId));
        if (!module.courseId().equals(courseId)) {
            throw new BusinessRuleException("MODULE_NOT_IN_COURSE", "Module does not belong to the specified course");
        }
        return moduleAccessReadPort.findModuleStudentStatuses(courseId, moduleId, pageQuery);
    }
}
