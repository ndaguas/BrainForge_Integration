package com.uce.brainForge.backEnd.identity.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.identity.application.query.dto.AccessRequestView;
import com.uce.brainForge.backEnd.identity.application.query.port.in.ListAccessRequestsUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.out.AccessRequestReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListAccessRequestsUseCaseImpl implements ListAccessRequestsUseCase {

    private final AccessRequestReadPort accessRequestReadPort;

    public ListAccessRequestsUseCaseImpl(AccessRequestReadPort accessRequestReadPort) {
        this.accessRequestReadPort = accessRequestReadPort;
    }

    @Override
    public PageResult<AccessRequestView> execute(String status, UUID institutionId, PageQuery pageQuery) {
        String normalizedStatus = (status != null && !status.isBlank())
                ? status.trim().toLowerCase(Locale.ROOT)
                : null;
        return accessRequestReadPort.findFiltered(normalizedStatus, institutionId, pageQuery);
    }
}
