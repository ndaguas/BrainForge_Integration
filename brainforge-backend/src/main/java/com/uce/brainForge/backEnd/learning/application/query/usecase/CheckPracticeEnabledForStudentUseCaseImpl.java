package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.learning.application.query.port.in.CheckPracticeEnabledForStudentUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class CheckPracticeEnabledForStudentUseCaseImpl implements CheckPracticeEnabledForStudentUseCase {

    private final LearningReadPort learningReadPort;

    public CheckPracticeEnabledForStudentUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public boolean execute(UUID practiceId, UUID studentId) {
        return learningReadPort.isPracticeEnabledForStudent(practiceId, studentId);
    }
}
