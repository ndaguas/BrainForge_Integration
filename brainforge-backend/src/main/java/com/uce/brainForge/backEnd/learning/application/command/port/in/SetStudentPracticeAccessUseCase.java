package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.application.command.dto.SetPracticeAccessCommand;
import com.uce.brainForge.backEnd.learning.domain.model.PracticeAccess;

public interface SetStudentPracticeAccessUseCase {
    PracticeAccess execute(SetPracticeAccessCommand command);
}
