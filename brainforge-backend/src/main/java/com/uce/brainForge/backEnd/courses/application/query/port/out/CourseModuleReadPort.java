package com.uce.brainForge.backEnd.courses.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseModuleView;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CourseModuleReadPort {
    Optional<CourseModuleView> findById(UUID id);

    boolean existsById(UUID id);

    List<CourseModuleView> findByCourseIdOrderByOrderIndex(UUID courseId);

    PageResult<CourseModuleView> findFiltered(UUID courseId, Boolean active, String query, PageQuery pageQuery);
}
