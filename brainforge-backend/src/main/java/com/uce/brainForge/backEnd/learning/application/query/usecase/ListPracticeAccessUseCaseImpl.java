package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeAccessView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListPracticeAccessUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListPracticeAccessUseCaseImpl implements ListPracticeAccessUseCase {

    private final LearningReadPort learningReadPort;

    public ListPracticeAccessUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public List<PracticeAccessView> execute(UUID practiceId) {
        return learningReadPort.findPracticeAccessByPracticeId(practiceId);
    }
}
