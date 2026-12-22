package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListPracticesByModuleUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningAccessCheckReadPort;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListPracticesByModuleUseCaseImpl implements ListPracticesByModuleUseCase {

    private final LearningReadPort learningReadPort;
    private final LearningAccessCheckReadPort accessCheckReadPort;

    public ListPracticesByModuleUseCaseImpl(LearningReadPort learningReadPort,
                                            LearningAccessCheckReadPort accessCheckReadPort) {
        this.learningReadPort = learningReadPort;
        this.accessCheckReadPort = accessCheckReadPort;
    }

    @Override
    public List<PracticeView> execute(UUID moduleId, AuthenticatedUser requester) {
        if (requester.isStudent() && !accessCheckReadPort.isModuleEnabledForStudent(moduleId, requester.userId())) {
            throw new ForbiddenException("MODULE_ACCESS_DENIED", "You do not have active access to this module");
        }
        List<PracticeView> practices = learningReadPort.findPracticesByModuleId(moduleId);
        if (requester.isStudent()) {
            return practices.stream().filter(PracticeView::active).toList();
        }
        return practices;
    }
}
