package com.uce.brainForge.backEnd.monitoring.domain.repository;

import com.uce.brainForge.backEnd.monitoring.domain.model.SystemLog;

public interface SystemLogRepository {
    SystemLog save(SystemLog log);
}
