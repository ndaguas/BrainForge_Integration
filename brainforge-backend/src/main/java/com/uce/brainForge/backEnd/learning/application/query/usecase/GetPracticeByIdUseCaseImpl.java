package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetPracticeByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningAccessCheckReadPort;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetPracticeByIdUseCaseImpl implements GetPracticeByIdUseCase {

    private final LearningReadPort learningReadPort;
    private final LearningAccessCheckReadPort accessCheckReadPort;

    public GetPracticeByIdUseCaseImpl(LearningReadPort learningReadPort,
                                      LearningAccessCheckReadPort accessCheckReadPort) {
        this.learningReadPort = learningReadPort;
        this.accessCheckReadPort = accessCheckReadPort;
    }

    @Override
    public PracticeView execute(UUID practiceId, AuthenticatedUser requester) {
        PracticeView practice = learningReadPort.findPracticeById(practiceId)
                .orElseThrow(() -> new ResourceNotFoundException("PRACTICE_NOT_FOUND", "Practice not found: " + practiceId));
        if (requester.isStudent()) {
            if (!practice.active()) {
                throw new BusinessRuleException("PRACTICE_INACTIVE", "Practice is not active");
            }
            boolean hasPracticeAccess = learningReadPort.isPracticeEnabledForStudent(practiceId, requester.userId());
            boolean hasModuleAccess = accessCheckReadPort.isModuleEnabledForStudent(practice.moduleId(), requester.userId());
            if (!hasPracticeAccess && !hasModuleAccess) {
                throw new ForbiddenException("PRACTICE_ACCESS_DENIED", "You do not have active access to this practice");
            }
        }
        return practice;
    }
}
