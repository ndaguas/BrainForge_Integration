package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.learning.application.query.dto.UserProgressView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListStudentProgressUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListStudentProgressUseCaseImpl implements ListStudentProgressUseCase {

    private final LearningReadPort learningReadPort;

    public ListStudentProgressUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public List<UserProgressView> execute(UUID studentId, UUID activityId) {
        if (activityId != null) {
            return learningReadPort.findProgressByStudentAndActivity(studentId, activityId)
                    .map(List::of)
                    .orElse(List.of());
        }
        return learningReadPort.findProgressByStudentId(studentId);
    }
}
