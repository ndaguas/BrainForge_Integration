package com.uce.brainForge.backEnd.learning.application.command.port.in;

import java.util.UUID;

public interface DeleteActivityUseCase {
    void execute(UUID activityId);
}
