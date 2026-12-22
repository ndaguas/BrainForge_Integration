package com.uce.brainForge.backEnd.organization.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.InstitutionView;
import com.uce.brainForge.backEnd.organization.application.query.port.in.ListInstitutionsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.out.InstitutionReadPort;
import org.springframework.transaction.annotation.Transactional;

public class ListInstitutionsUseCaseImpl implements ListInstitutionsUseCase {

    private final InstitutionReadPort institutionReadPort;

    public ListInstitutionsUseCaseImpl(InstitutionReadPort institutionReadPort) {
        this.institutionReadPort = institutionReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<InstitutionView> execute(Boolean activeOnly, PageQuery pageQuery) {
        return institutionReadPort.findAll(activeOnly, pageQuery);
    }
}
