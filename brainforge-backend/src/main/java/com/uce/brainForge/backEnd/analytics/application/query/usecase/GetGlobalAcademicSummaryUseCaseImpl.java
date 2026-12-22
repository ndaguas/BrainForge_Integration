package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.GlobalAcademicSummaryView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetGlobalAcademicSummaryUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class GetGlobalAcademicSummaryUseCaseImpl implements GetGlobalAcademicSummaryUseCase {

    private final AcademicAnalyticsReadPort readPort;

    public GetGlobalAcademicSummaryUseCaseImpl(AcademicAnalyticsReadPort readPort) {
        this.readPort = readPort;
    }

    @Override
    public GlobalAcademicSummaryView execute() {
        return readPort.getGlobalSummary();
    }
}
