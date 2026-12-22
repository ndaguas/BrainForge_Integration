package com.uce.brainForge.backEnd.organization.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.AcademicPeriodView;
import com.uce.brainForge.backEnd.organization.application.query.port.in.ListAcademicPeriodsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.out.AcademicPeriodReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class ListAcademicPeriodsUseCaseImpl implements ListAcademicPeriodsUseCase {

    private final AcademicPeriodReadPort academicPeriodReadPort;

    public ListAcademicPeriodsUseCaseImpl(AcademicPeriodReadPort academicPeriodReadPort) {
        this.academicPeriodReadPort = academicPeriodReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<AcademicPeriodView> execute(UUID institutionId, Boolean activeOnly, Boolean visibleOnly, PageQuery pageQuery) {
        return academicPeriodReadPort.findAll(institutionId, activeOnly, visibleOnly, pageQuery);
    }
}
