package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseModuleView;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseModuleReadPort;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseModuleEntity;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository.CourseModuleJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CourseModuleQueryAdapter implements CourseModuleReadPort {

    private final CourseModuleJpaRepository jpaRepository;

    public CourseModuleQueryAdapter(CourseModuleJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<CourseModuleView> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toView);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public List<CourseModuleView> findByCourseIdOrderByOrderIndex(UUID courseId) {
        return jpaRepository.findByCourseIdOrderByOrderIndexAsc(courseId)
                .stream()
                .map(this::toView)
                .toList();
    }

    @Override
    public PageResult<CourseModuleView> findFiltered(UUID courseId, Boolean active, String query, PageQuery pageQuery) {
        String pattern = (query != null && !query.isBlank())
                ? "%" + query.trim().toLowerCase(Locale.ROOT) + "%"
                : null;
        Page<CourseModuleEntity> page = jpaRepository.findFiltered(
                courseId, active, pattern, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private CourseModuleView toView(CourseModuleEntity e) {
        return new CourseModuleView(
                e.getId(), e.getCourseId(), e.getModuleKey(), e.getTitle(),
                e.getDescription(), e.getOrderIndex(), e.getDisponibilidadTecnica(),
                e.isActive(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
