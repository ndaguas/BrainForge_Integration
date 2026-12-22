package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseModuleView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListAllCourseModulesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseModuleReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class ListAllCourseModulesUseCaseImpl implements ListAllCourseModulesUseCase {

    private final CourseModuleReadPort courseModuleReadPort;

    public ListAllCourseModulesUseCaseImpl(CourseModuleReadPort courseModuleReadPort) {
        this.courseModuleReadPort = courseModuleReadPort;
    }

    @Override
    public PageResult<CourseModuleView> execute(UUID courseId, Boolean active, String query, PageQuery pageQuery) {
        String normalizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        return courseModuleReadPort.findFiltered(courseId, active, normalizedQuery, pageQuery);
    }
}
