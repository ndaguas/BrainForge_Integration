package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;
import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeAccessView;
import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeView;
import com.uce.brainForge.backEnd.learning.application.query.dto.StudentPracticeAccessView;
import com.uce.brainForge.backEnd.learning.application.query.dto.UserProgressView;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.ActivityAttemptEntity;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.ActivityEntity;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.PracticeAccessEntity;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.PracticeEntity;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.StudentPracticeAccessViewEntity;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.UserProgressEntity;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.ActivityAttemptJpaRepository;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.ActivityJpaRepository;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.PracticeAccessJpaRepository;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.PracticeJpaRepository;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.StudentPracticeAccessViewJpaRepository;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.UserProgressJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Repository
public class LearningQueryAdapter implements LearningReadPort {

    private final ActivityJpaRepository activityRepo;
    private final ActivityAttemptJpaRepository attemptRepo;
    private final PracticeJpaRepository practiceRepo;
    private final PracticeAccessJpaRepository practiceAccessRepo;
    private final StudentPracticeAccessViewJpaRepository studentPracticeAccessRepo;
    private final UserProgressJpaRepository userProgressRepo;

    public LearningQueryAdapter(ActivityJpaRepository activityRepo,
                                         ActivityAttemptJpaRepository attemptRepo,
                                         PracticeJpaRepository practiceRepo,
                                         PracticeAccessJpaRepository practiceAccessRepo,
                                         StudentPracticeAccessViewJpaRepository studentPracticeAccessRepo,
                                         UserProgressJpaRepository userProgressRepo) {
        this.activityRepo = activityRepo;
        this.attemptRepo = attemptRepo;
        this.practiceRepo = practiceRepo;
        this.practiceAccessRepo = practiceAccessRepo;
        this.studentPracticeAccessRepo = studentPracticeAccessRepo;
        this.userProgressRepo = userProgressRepo;
    }

    @Override
    public Optional<ActivityView> findActivityById(UUID id) {
        return activityRepo.findById(id).map(this::toActivityView);
    }

    @Override
    public List<ActivityView> findActivitiesByModuleId(UUID moduleId) {
        return activityRepo.findByModuleIdOrderByOrderIndexAsc(moduleId).stream().map(this::toActivityView).toList();
    }

    @Override
    public PageResult<ActivityView> findActivitiesFiltered(UUID moduleId,
                                                           UUID courseId,
                                                           Boolean active,
                                                           String query,
                                                           PageQuery pageQuery) {
        String pattern = (query != null && !query.isBlank())
                ? "%" + query.trim().toLowerCase(Locale.ROOT) + "%"
                : null;
        Page<ActivityEntity> page = activityRepo.findFiltered(
                moduleId, courseId, active, pattern, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toActivityView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public Optional<ActivityAttemptView> findActivityAttemptById(UUID id) {
        return attemptRepo.findById(id).map(this::toAttemptView);
    }

    @Override
    public List<ActivityAttemptView> findAttemptsByActivityId(UUID activityId) {
        return attemptRepo.findByActivityIdOrderByStartedAtDesc(activityId).stream().map(this::toAttemptView).toList();
    }

    @Override
    public List<ActivityAttemptView> findAttemptsByActivityIdAndStudentId(UUID activityId, UUID studentId) {
        return attemptRepo.findByActivityIdAndStudentIdOrderByAttemptNumberAsc(activityId, studentId)
                .stream().map(this::toAttemptView).toList();
    }

    @Override
    public PageResult<ActivityAttemptView> findAttemptsFiltered(UUID activityId,
                                                                UUID courseId,
                                                                UUID studentId,
                                                                String status,
                                                                PageQuery pageQuery) {
        Page<ActivityAttemptEntity> page = attemptRepo.findFiltered(
                activityId, courseId, studentId, status, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toAttemptView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public Optional<PracticeView> findPracticeById(UUID id) {
        return practiceRepo.findById(id).map(this::toPracticeView);
    }

    @Override
    public List<PracticeView> findPracticesByModuleId(UUID moduleId) {
        return practiceRepo.findByModuleIdOrderByOrderIndexAsc(moduleId).stream().map(this::toPracticeView).toList();
    }

    @Override
    public List<PracticeAccessView> findPracticeAccessByPracticeId(UUID practiceId) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return practiceAccessRepo.findByPracticeIdOrderByUpdatedAtDesc(practiceId)
                .stream().map(e -> toPracticeAccessView(e, now)).toList();
    }

    @Override
    public boolean isPracticeEnabledForStudent(UUID practiceId, UUID studentId) {
        return practiceAccessRepo.isPracticeEnabled(practiceId, studentId);
    }

    @Override
    public List<StudentPracticeAccessView> findStudentPracticeAccess(UUID studentId, UUID moduleId) {
        List<StudentPracticeAccessViewEntity> entities = moduleId != null
                ? studentPracticeAccessRepo.findByStudentIdAndModuleId(studentId, moduleId)
                : studentPracticeAccessRepo.findByStudentId(studentId);
        return entities.stream().map(e -> new StudentPracticeAccessView(
                e.getId(), e.getPracticeId(), e.getModuleId(), e.getCourseId(),
                e.getAcademicPeriodId(), e.isPeriodVisible(), e.getStudentId(),
                e.getPracticeTitle(), e.isEnabled(), e.isCurrentlyEnabled(),
                e.getEnabledAt(), e.getDisabledAt(), e.getExpiresAt()
        )).toList();
    }

    @Override
    public Optional<UserProgressView> findProgressByStudentAndActivity(UUID studentId, UUID activityId) {
        return userProgressRepo.findByStudentIdAndActivityId(studentId, activityId).map(this::toProgressView);
    }

    @Override
    public List<UserProgressView> findProgressByStudentId(UUID studentId) {
        return userProgressRepo.findByStudentIdOrderByUpdatedAtDesc(studentId).stream().map(this::toProgressView).toList();
    }

    @Override
    public List<UserProgressView> findProgressByActivityId(UUID activityId) {
        return userProgressRepo.findByActivityIdOrderByUpdatedAtDesc(activityId).stream().map(this::toProgressView).toList();
    }

    private ActivityView toActivityView(ActivityEntity e) {
        return new ActivityView(
                e.getId(), e.getModuleId(), e.getTitle(), e.getInstructions(),
                CollectionUtils.unmodifiableListOfMaps(e.getQuestions()),
                e.getOrderIndex(), e.getDurationMinutes(), e.getClosingDate(),
                e.getMaxAttempts(), e.isActive(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private ActivityAttemptView toAttemptView(ActivityAttemptEntity e) {
        return new ActivityAttemptView(
                e.getId(), e.getActivityId(), e.getStudentId(), e.getAttemptNumber(),
                CollectionUtils.unmodifiableMap(e.getProgressData()),
                DeliveryStatus.fromDbValue(e.getEstadoEntrega()),
                e.getMaxAttempts(), e.getScore(), e.getCorrectCount(), e.getTotalCount(),
                e.getStartedAt(), e.getCompletedAt(), e.getUpdatedAt()
        );
    }

    private PracticeView toPracticeView(PracticeEntity e) {
        return new PracticeView(
                e.getId(), e.getModuleId(), e.getTitle(), e.getDescription(),
                e.getPracticeType(), e.getAiModelId(), e.getInstructions(),
                CollectionUtils.unmodifiableMap(e.getContent()),
                e.getOrderIndex(), e.isActive(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private PracticeAccessView toPracticeAccessView(PracticeAccessEntity e, OffsetDateTime now) {
        boolean currentlyEnabled = e.isEnabled()
                && (e.getExpiresAt() == null || e.getExpiresAt().isAfter(now))
                && (e.getDisabledAt() == null || e.getDisabledAt().isAfter(now));
        return new PracticeAccessView(
                e.getId(), e.getPracticeId(), e.getStudentId(), e.isEnabled(), currentlyEnabled,
                e.getEnabledBy(), e.getEnabledAt(), e.getDisabledAt(), e.getExpiresAt(),
                e.getNotes(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private UserProgressView toProgressView(UserProgressEntity e) {
        return new UserProgressView(
                e.getId(), e.getStudentId(), e.getActivityId(), e.getStatus(),
                e.getProgressPct(), e.getLastAccessedAt(), e.getCompletedAt(), e.getUpdatedAt()
        );
    }
}
