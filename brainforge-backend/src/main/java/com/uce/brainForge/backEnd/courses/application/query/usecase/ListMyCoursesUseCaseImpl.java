package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListMyCoursesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class ListMyCoursesUseCaseImpl implements ListMyCoursesUseCase {

    private final CourseReadPort courseReadPort;

    public ListMyCoursesUseCaseImpl(CourseReadPort courseReadPort) {
        this.courseReadPort = courseReadPort;
    }

    @Override
    public PageResult<CourseView> execute(AuthenticatedUser user, PageQuery pageQuery) {
        if (user.isStudent()) {
            return courseReadPort.findByStudentId(user.userId(), pageQuery);
        }
        return courseReadPort.findByManagerId(user.userId(), pageQuery);
    }
}
