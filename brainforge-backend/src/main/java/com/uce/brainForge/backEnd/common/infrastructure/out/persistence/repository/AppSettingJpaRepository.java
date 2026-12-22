package com.uce.brainForge.backEnd.common.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.common.infrastructure.out.persistence.entity.AppSettingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppSettingJpaRepository extends JpaRepository<AppSettingEntity, String> {
    Optional<AppSettingEntity> findByKey(String key);

    List<AppSettingEntity> findAllByOrderByKeyAsc();

    List<AppSettingEntity> findByValueTypeOrderByKeyAsc(String valueType);
}
