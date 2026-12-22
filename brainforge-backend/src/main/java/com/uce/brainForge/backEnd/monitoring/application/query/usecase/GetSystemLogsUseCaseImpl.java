package com.uce.brainForge.backEnd.monitoring.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetSystemLogsUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.SystemLogReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.UUID;

@Transactional(readOnly = true)
public class GetSystemLogsUseCaseImpl implements GetSystemLogsUseCase {

    private final SystemLogReadPort systemLogReadPort;

    public GetSystemLogsUseCaseImpl(SystemLogReadPort systemLogReadPort) {
        this.systemLogReadPort = systemLogReadPort;
    }

    @Override
    public PageResult<SystemLogView> execute(String level,
                                             String category,
                                             UUID actorUserId,
                                             String query,
                                             OffsetDateTime from,
                                             OffsetDateTime to,
                                             PageQuery pageQuery) {
        String normalizedLevel = (level != null && !level.isBlank()) ? level.trim().toUpperCase(Locale.ROOT) : null;
        String normalizedCategory = (category != null && !category.isBlank()) ? category.trim() : null;
        String normalizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        return systemLogReadPort.findFiltered(normalizedLevel, normalizedCategory, actorUserId, normalizedQuery, from, to, pageQuery);
    }
}
