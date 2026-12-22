package com.uce.brainForge.backEnd.common.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.application.query.dto.AppSettingView;
import com.uce.brainForge.backEnd.common.application.query.port.out.AppSettingReadPort;
import com.uce.brainForge.backEnd.common.infrastructure.out.persistence.entity.AppSettingEntity;
import com.uce.brainForge.backEnd.common.infrastructure.out.persistence.repository.AppSettingJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AppSettingQueryAdapter implements AppSettingReadPort {

    private final AppSettingJpaRepository readJpaRepository;

    public AppSettingQueryAdapter(AppSettingJpaRepository readJpaRepository) {
        this.readJpaRepository = readJpaRepository;
    }

    @Override
    public Optional<AppSettingView> findByKey(String key) {
        return readJpaRepository.findByKey(key).map(this::toView);
    }

    @Override
    public List<AppSettingView> findAll(String valueType) {
        List<AppSettingEntity> entities = (valueType != null && !valueType.isBlank())
                ? readJpaRepository.findByValueTypeOrderByKeyAsc(valueType.trim())
                : readJpaRepository.findAllByOrderByKeyAsc();
        return entities.stream().map(this::toView).toList();
    }

    private AppSettingView toView(AppSettingEntity entity) {
        return new AppSettingView(
                entity.getKey(),
                entity.getValue(),
                entity.getValueType(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
