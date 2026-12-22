package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.learning.application.query.dto.StudentPracticeAccessView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListStudentPracticeAccessUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListStudentPracticeAccessUseCaseImpl implements ListStudentPracticeAccessUseCase {

    private final LearningReadPort learningReadPort;

    public ListStudentPracticeAccessUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public List<StudentPracticeAccessView> execute(UUID studentId, UUID moduleId) {
        return learningReadPort.findStudentPracticeAccess(studentId, moduleId);
    }
}
