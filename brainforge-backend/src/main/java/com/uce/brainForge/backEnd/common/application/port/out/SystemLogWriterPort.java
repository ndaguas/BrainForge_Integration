package com.uce.brainForge.backEnd.common.application.port.out;

import java.util.Map;
import java.util.UUID;

public interface SystemLogWriterPort {
    void record(String level,
                String category,
                String action,
                UUID actorUserId,
                String resourceType,
                String resourceId,
                String message,
                Map<String, Object> details,
                String ipAddress);
}
