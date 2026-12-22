package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentActivityItemView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListStudentAllActivitiesUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListStudentAllActivitiesUseCaseImpl implements ListStudentAllActivitiesUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public ListStudentAllActivitiesUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public List<StudentActivityItemView> execute(UUID studentId, UUID courseId, String status) {
        String normalized = (status != null && !status.isBlank()) ? status.trim().toLowerCase(Locale.ROOT) : null;
        return readPort.listStudentActivities(studentId, courseId, normalized);
    }
}
