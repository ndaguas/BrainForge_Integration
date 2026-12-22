package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetStudentActivityViewUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningAccessCheckReadPort;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetStudentActivityViewUseCaseImpl implements GetStudentActivityViewUseCase {

    private final LearningReadPort learningReadPort;
    private final LearningAccessCheckReadPort accessCheckReadPort;

    public GetStudentActivityViewUseCaseImpl(LearningReadPort learningReadPort,
                                             LearningAccessCheckReadPort accessCheckReadPort) {
        this.learningReadPort = learningReadPort;
        this.accessCheckReadPort = accessCheckReadPort;
    }

    @Override
    public ActivityView execute(UUID id, UUID studentId) {
        ActivityView activity = learningReadPort.findActivityById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_NOT_FOUND", "Activity not found: " + id));
        if (!activity.active()) {
            throw new BusinessRuleException("ACTIVITY_INACTIVE", "Activity is not active");
        }
        if (!accessCheckReadPort.isModuleEnabledForStudent(activity.moduleId(), studentId)) {
            throw new ForbiddenException("MODULE_ACCESS_DENIED", "You do not have active access to this module");
        }
        return new ActivityView(
                activity.id(), activity.moduleId(), activity.title(), activity.instructions(),
                LearningQuerySupport.sanitizeQuestions(activity.questions()), activity.orderIndex(),
                activity.durationMinutes(), activity.closingDate(), activity.maxAttempts(),
                activity.active(), activity.createdAt(), activity.updatedAt()
        );
    }
}
