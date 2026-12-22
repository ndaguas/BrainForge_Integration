package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseByCodeUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class GetCourseByCodeUseCaseImpl implements GetCourseByCodeUseCase {

    private final CourseReadPort courseReadPort;

    public GetCourseByCodeUseCaseImpl(CourseReadPort courseReadPort) {
        this.courseReadPort = courseReadPort;
    }

    @Override
    public CourseView execute(String code) {
        return courseReadPort.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course not found with code: " + code));
    }
}
