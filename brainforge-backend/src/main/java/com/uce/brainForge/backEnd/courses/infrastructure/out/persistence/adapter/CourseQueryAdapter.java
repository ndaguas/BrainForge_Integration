package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseStatisticsView;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseStudentView;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseEntity;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseStudentEntity;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository.CourseModuleJpaRepository;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository.CourseJpaRepository;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository.CourseStudentJpaRepository;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUsersByIdsUseCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class CourseQueryAdapter implements CourseReadPort {

    private final CourseJpaRepository courseJpaRepository;
    private final CourseStudentJpaRepository courseStudentJpaRepository;
    private final CourseModuleJpaRepository courseModuleJpaRepository;
    private final GetUsersByIdsUseCase getUsersByIdsUseCase;

    public CourseQueryAdapter(CourseJpaRepository courseJpaRepository,
                                       CourseStudentJpaRepository courseStudentJpaRepository,
                                       CourseModuleJpaRepository courseModuleJpaRepository,
                                       GetUsersByIdsUseCase getUsersByIdsUseCase) {
        this.courseJpaRepository = courseJpaRepository;
        this.courseStudentJpaRepository = courseStudentJpaRepository;
        this.courseModuleJpaRepository = courseModuleJpaRepository;
        this.getUsersByIdsUseCase = getUsersByIdsUseCase;
    }

    @Override
    public Optional<CourseView> findById(UUID id) {
        return courseJpaRepository.findById(id).map(this::toCourseView);
    }

    @Override
    public Optional<CourseView> findByCode(String code) {
        return courseJpaRepository.findByCode(code).map(this::toCourseView);
    }

    @Override
    public PageResult<CourseView> findFiltered(String query,
                                               UUID academicPeriodId,
                                               UUID professorId,
                                               UUID institutionId,
                                               Boolean active,
                                               PageQuery pageQuery) {
        String pattern = (query != null && !query.isBlank())
                ? "%" + query.trim().toLowerCase(Locale.ROOT) + "%"
                : null;
        Page<CourseEntity> page = courseJpaRepository.findFiltered(
                pattern, academicPeriodId, professorId, institutionId, active,
                PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toCourseView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public PageResult<CourseView> findByStudentId(UUID studentId, PageQuery pageQuery) {
        Page<CourseEntity> page = courseJpaRepository.findByStudentId(
                studentId, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toCourseView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public PageResult<CourseView> findByManagerId(UUID userId, PageQuery pageQuery) {
        Page<CourseEntity> page = courseJpaRepository.findByManagerId(
                userId, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toCourseView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public PageResult<CourseStudentView> findEnrolledStudents(UUID courseId, PageQuery pageQuery) {
        Page<CourseStudentEntity> page = courseStudentJpaRepository.findByCourseId(
                courseId, PageRequest.of(pageQuery.page(), pageQuery.size()));
        List<UUID> studentIds = page.getContent().stream().map(cs -> cs.getId().getStudentId()).toList();
        Map<UUID, UserView> usersById = getUsersByIdsUseCase.execute(studentIds)
                .stream()
                .collect(Collectors.toMap(UserView::id, Function.identity()));

        List<CourseStudentView> views = page.getContent().stream().map(cs -> {
            UUID sid = cs.getId().getStudentId();
            UserView user = usersById.get(sid);
            return new CourseStudentView(
                    cs.getId().getCourseId(),
                    sid,
                    user != null ? user.fullName() : null,
                    user != null ? user.email() : null,
                    cs.getEnrollmentNumber(),
                    cs.isAccessEnabled(),
                    cs.getEnrolledAt()
            );
        }).toList();
        return PageResult.of(views, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public boolean hasActiveStudentAccess(UUID courseId, UUID studentId) {
        return courseStudentJpaRepository.hasActiveStudentAccess(courseId, studentId);
    }

    @Override
    public CourseStatisticsView getCourseStatistics(UUID courseId) {
        long totalStudents = courseStudentJpaRepository.countByCourseId(courseId);
        long activeAccessStudents = courseStudentJpaRepository.countActiveByCourseId(courseId);
        long totalModules = courseModuleJpaRepository.countByCourseId(courseId);
        long activeModules = courseModuleJpaRepository.countByCourseIdAndIsActiveTrue(courseId);
        long studentsWithEvaluations = courseJpaRepository.countDistinctStudentsWithEvaluations(courseId);
        return new CourseStatisticsView(
                courseId, totalStudents, activeAccessStudents, totalModules, activeModules, studentsWithEvaluations
        );
    }

    private CourseView toCourseView(CourseEntity e) {
        return new CourseView(
                e.getId(), e.getTitle(), e.getDescription(), e.getAcademicPeriodId(),
                e.getInstitutionId(), e.getDepartmentId(), e.getProfessorId(),
                e.getCreatedBy(), e.getParalelo(), e.isActive(), e.getCode(),
                e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
