package com.uce.brainForge.backEnd.organization.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.InstitutionView;

public interface ListInstitutionsUseCase {
    PageResult<InstitutionView> execute(Boolean activeOnly, PageQuery pageQuery);
}
