package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListCoursesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class ListCoursesUseCaseImpl implements ListCoursesUseCase {

    private final CourseReadPort courseReadPort;

    public ListCoursesUseCaseImpl(CourseReadPort courseReadPort) {
        this.courseReadPort = courseReadPort;
    }

    @Override
    public PageResult<CourseView> execute(String query,
                                          UUID academicPeriodId,
                                          UUID professorId,
                                          UUID institutionId,
                                          Boolean active,
                                          PageQuery pageQuery) {
        String normalizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        return courseReadPort.findFiltered(normalizedQuery, academicPeriodId, professorId, institutionId, active, pageQuery);
    }
}
