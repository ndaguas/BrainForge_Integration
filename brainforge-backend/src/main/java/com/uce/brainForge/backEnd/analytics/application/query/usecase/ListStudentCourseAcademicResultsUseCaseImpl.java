package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentCourseAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListStudentCourseAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListStudentCourseAcademicResultsUseCaseImpl implements ListStudentCourseAcademicResultsUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public ListStudentCourseAcademicResultsUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public List<StudentCourseAcademicResultView> execute(UUID studentId, UUID courseId) {
        return readPort.listStudentCourseAcademicResults(studentId, courseId);
    }
}
