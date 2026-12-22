package com.uce.brainForge.backEnd.common.application.query.port.out;

import com.uce.brainForge.backEnd.common.application.query.dto.AppSettingView;

import java.util.List;
import java.util.Optional;

public interface AppSettingReadPort {
    Optional<AppSettingView> findByKey(String key);

    List<AppSettingView> findAll(String valueType);
}
