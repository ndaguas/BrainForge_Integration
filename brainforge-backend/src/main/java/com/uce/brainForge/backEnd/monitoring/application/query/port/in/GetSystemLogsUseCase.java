package com.uce.brainForge.backEnd.monitoring.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface GetSystemLogsUseCase {
    PageResult<SystemLogView> execute(String level,
                                      String category,
                                      UUID actorUserId,
                                      String query,
                                      OffsetDateTime from,
                                      OffsetDateTime to,
                                      PageQuery pageQuery);
}
