package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentCourseProgressView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListStudentCoursesProgressUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListStudentCoursesProgressUseCaseImpl implements ListStudentCoursesProgressUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public ListStudentCoursesProgressUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public List<StudentCourseProgressView> execute(UUID studentId) {
        return readPort.listStudentCoursesProgress(studentId);
    }
}
