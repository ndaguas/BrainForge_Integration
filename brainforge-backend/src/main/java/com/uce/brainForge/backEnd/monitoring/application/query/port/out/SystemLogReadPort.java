package com.uce.brainForge.backEnd.monitoring.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SystemLogReadPort {
    PageResult<SystemLogView> findFiltered(String level,
                                           String category,
                                           UUID actorUserId,
                                           String query,
                                           OffsetDateTime from,
                                           OffsetDateTime to,
                                           PageQuery pageQuery);

    List<SystemLogView> findLatest(int limit);

    Optional<SystemLogView> findById(UUID id);
}
