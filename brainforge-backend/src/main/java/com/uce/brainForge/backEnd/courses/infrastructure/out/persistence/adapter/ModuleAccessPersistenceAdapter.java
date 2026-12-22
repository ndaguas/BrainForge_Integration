package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.ModuleStudentStatusView;
import com.uce.brainForge.backEnd.courses.application.query.dto.StudentModuleAccessView;
import com.uce.brainForge.backEnd.courses.application.query.port.out.ModuleAccessReadPort;
import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;
import com.uce.brainForge.backEnd.courses.domain.repository.ModuleAccessRepository;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseStudentEntity;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.ModuleAccessEntity;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.StudentModuleAccessViewEntity;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.mapper.CoursesPersistenceMapper;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository.CourseStudentJpaRepository;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository.ModuleAccessJpaRepository;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository.StudentModuleAccessViewJpaRepository;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUsersByIdsUseCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class ModuleAccessPersistenceAdapter implements ModuleAccessRepository, ModuleAccessReadPort {

    private final ModuleAccessJpaRepository moduleAccessJpaRepository;
    private final StudentModuleAccessViewJpaRepository viewJpaRepository;
    private final CourseStudentJpaRepository courseStudentJpaRepository;
    private final GetUsersByIdsUseCase getUsersByIdsUseCase;

    public ModuleAccessPersistenceAdapter(ModuleAccessJpaRepository moduleAccessJpaRepository,
                                          StudentModuleAccessViewJpaRepository viewJpaRepository,
                                          CourseStudentJpaRepository courseStudentJpaRepository,
                                          GetUsersByIdsUseCase getUsersByIdsUseCase) {
        this.moduleAccessJpaRepository = moduleAccessJpaRepository;
        this.viewJpaRepository = viewJpaRepository;
        this.courseStudentJpaRepository = courseStudentJpaRepository;
        this.getUsersByIdsUseCase = getUsersByIdsUseCase;
    }

    @Override
    public ModuleAccess save(ModuleAccess access) {
        return CoursesPersistenceMapper.toDomain(
                moduleAccessJpaRepository.save(CoursesPersistenceMapper.toEntity(access)));
    }

    @Override
    public List<ModuleAccess> saveAll(List<ModuleAccess> accesses) {
        var entities = accesses.stream().map(CoursesPersistenceMapper::toEntity).toList();
        return moduleAccessJpaRepository.saveAll(entities).stream()
                .map(CoursesPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<ModuleAccess> findByModuleIdAndStudentId(UUID moduleId, UUID studentId) {
        return moduleAccessJpaRepository.findByModuleIdAndStudentId(moduleId, studentId)
                .map(CoursesPersistenceMapper::toDomain);
    }

    @Override
    public List<ModuleAccess> findByModuleIdAndStudentIdIn(UUID moduleId, List<UUID> studentIds) {
        if (studentIds == null || studentIds.isEmpty()) {
            return List.of();
        }
        return moduleAccessJpaRepository.findAllByModuleIdAndStudentIdIn(moduleId, studentIds)
                .stream()
                .map(CoursesPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean isModuleEnabledForStudent(UUID moduleId, UUID studentId) {
        return moduleAccessJpaRepository.isModuleEnabled(moduleId, studentId);
    }

    @Override
    public List<StudentModuleAccessView> findStudentModuleAccess(UUID studentId, UUID courseId) {
        List<StudentModuleAccessViewEntity> entities = courseId != null
                ? viewJpaRepository.findByStudentIdAndCourseId(studentId, courseId)
                : viewJpaRepository.findByStudentId(studentId);
        return entities.stream().map(e -> new StudentModuleAccessView(
                e.getId(), e.getModuleId(), e.getCourseId(), e.getAcademicPeriodId(),
                e.isPeriodVisible(), e.getStudentId(), e.getModuleTitle(), e.isEnabled(),
                e.isCurrentlyEnabled(), e.getEnabledAt(), e.getDisabledAt(), e.getExpiresAt()
        )).toList();
    }

    @Override
    public PageResult<ModuleStudentStatusView> findModuleStudentStatuses(UUID courseId, UUID moduleId, PageQuery pageQuery) {
        Page<CourseStudentEntity> studentPage = courseStudentJpaRepository.findByCourseId(
                courseId, PageRequest.of(pageQuery.page(), pageQuery.size()));
        List<UUID> studentIds = studentPage.getContent().stream().map(cs -> cs.getId().getStudentId()).toList();
        if (studentIds.isEmpty()) {
            return PageResult.of(List.of(), studentPage.getNumber(), studentPage.getSize(), studentPage.getTotalElements());
        }

        Map<UUID, UserView> usersById = getUsersByIdsUseCase.execute(studentIds)
                .stream()
                .collect(Collectors.toMap(UserView::id, Function.identity()));
        Map<UUID, ModuleAccessEntity> accessByStudent = moduleAccessJpaRepository
                .findAllByModuleIdAndStudentIdIn(moduleId, studentIds)
                .stream()
                .collect(Collectors.toMap(ModuleAccessEntity::getStudentId, Function.identity()));

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        List<ModuleStudentStatusView> views = studentPage.getContent().stream().map(cs -> {
            UUID sid = cs.getId().getStudentId();
            UserView user = usersById.get(sid);
            ModuleAccessEntity access = accessByStudent.get(sid);
            boolean enabled = access != null && access.isEnabled();
            boolean currentlyEnabled = enabled
                    && (access.getExpiresAt() == null || access.getExpiresAt().isAfter(now))
                    && (access.getDisabledAt() == null || access.getDisabledAt().isAfter(now));
            return new ModuleStudentStatusView(
                    sid,
                    user != null ? user.fullName() : null,
                    user != null ? user.email() : null,
                    cs.getEnrollmentNumber(),
                    cs.isAccessEnabled(),
                    enabled,
                    currentlyEnabled,
                    access != null ? access.getEnabledAt() : null,
                    access != null ? access.getDisabledAt() : null,
                    access != null ? access.getExpiresAt() : null,
                    access != null ? access.getNotes() : null
            );
        }).toList();

        return PageResult.of(views, studentPage.getNumber(), studentPage.getSize(), studentPage.getTotalElements());
    }
}
