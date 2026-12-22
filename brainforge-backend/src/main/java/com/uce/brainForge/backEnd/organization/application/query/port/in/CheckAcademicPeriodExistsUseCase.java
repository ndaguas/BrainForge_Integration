package com.uce.brainForge.backEnd.organization.application.query.port.in;

import java.util.UUID;

public interface CheckAcademicPeriodExistsUseCase {
    boolean execute(UUID id);
}
