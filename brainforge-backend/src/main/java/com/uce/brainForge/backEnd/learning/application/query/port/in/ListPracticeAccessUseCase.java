package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeAccessView;

import java.util.List;
import java.util.UUID;

public interface ListPracticeAccessUseCase {
    List<PracticeAccessView> execute(UUID practiceId);
}
