package com.uce.brainForge.backEnd.learning.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;
import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeAccessView;
import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeView;
import com.uce.brainForge.backEnd.learning.application.query.dto.StudentPracticeAccessView;
import com.uce.brainForge.backEnd.learning.application.query.dto.UserProgressView;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LearningReadPort {
    Optional<ActivityView> findActivityById(UUID id);

    List<ActivityView> findActivitiesByModuleId(UUID moduleId);

    PageResult<ActivityView> findActivitiesFiltered(UUID moduleId, UUID courseId, Boolean active, String query, PageQuery pageQuery);

    Optional<ActivityAttemptView> findActivityAttemptById(UUID id);

    List<ActivityAttemptView> findAttemptsByActivityId(UUID activityId);

    List<ActivityAttemptView> findAttemptsByActivityIdAndStudentId(UUID activityId, UUID studentId);

    PageResult<ActivityAttemptView> findAttemptsFiltered(UUID activityId, UUID courseId, UUID studentId, String status, PageQuery pageQuery);

    Optional<PracticeView> findPracticeById(UUID id);

    List<PracticeView> findPracticesByModuleId(UUID moduleId);

    List<PracticeAccessView> findPracticeAccessByPracticeId(UUID practiceId);

    boolean isPracticeEnabledForStudent(UUID practiceId, UUID studentId);

    List<StudentPracticeAccessView> findStudentPracticeAccess(UUID studentId, UUID moduleId);

    Optional<UserProgressView> findProgressByStudentAndActivity(UUID studentId, UUID activityId);

    List<UserProgressView> findProgressByStudentId(UUID studentId);

    List<UserProgressView> findProgressByActivityId(UUID activityId);
}
