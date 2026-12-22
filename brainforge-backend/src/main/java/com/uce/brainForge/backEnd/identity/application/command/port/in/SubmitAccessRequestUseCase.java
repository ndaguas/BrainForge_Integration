package com.uce.brainForge.backEnd.identity.application.command.port.in;

import com.uce.brainForge.backEnd.identity.application.command.dto.SubmitAccessRequestCommand;
import com.uce.brainForge.backEnd.identity.domain.model.AccessRequest;

public interface SubmitAccessRequestUseCase {
    AccessRequest execute(SubmitAccessRequestCommand command);
}
