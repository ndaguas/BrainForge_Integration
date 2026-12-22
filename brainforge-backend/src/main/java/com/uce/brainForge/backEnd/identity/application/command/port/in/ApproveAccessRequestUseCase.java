package com.uce.brainForge.backEnd.identity.application.command.port.in;

import com.uce.brainForge.backEnd.identity.application.command.dto.DecideAccessRequestCommand;
import com.uce.brainForge.backEnd.identity.domain.model.AccessRequest;

public interface ApproveAccessRequestUseCase {
    AccessRequest execute(DecideAccessRequestCommand command);
}
