package com.uce.brainForge.backEnd.analytics.application.query.port.out;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ActivityNoteReportRowView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.CourseAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.CoursePerformanceView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.ExamNoteReportRowView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.GlobalAcademicSummaryView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentActivityItemView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentCourseAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentCourseProgressView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityCourseAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.UserReportRowView;
import com.uce.brainForge.backEnd.common.shared.UserRole;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AcademicAnalyticsReadPort {

    boolean canUserManageCourse(UUID courseId, UUID userId);

    boolean courseExists(UUID courseId);

    GlobalAcademicSummaryView getGlobalSummary();

    List<UniversityAcademicResultView> listUniversityAcademicResults(String query, Boolean active);

    Optional<UniversityAcademicResultView> findUniversityAcademicResult(UUID institutionId);

    List<UniversityCourseAcademicResultView> listUniversityCourseResults(UUID institutionId,
                                                                         UUID academicPeriodId,
                                                                         String query,
                                                                         Boolean active);

    Optional<CourseAcademicInfoView> findCourseAcademicInfo(UUID courseId);

    List<StudentAcademicInfoView> listCourseStudentsAcademicInfo(UUID courseId, String query, Boolean accessEnabled);

    Optional<StudentAcademicInfoView> findStudentAcademicInfo(UUID courseId, UUID studentId);

    List<CoursePerformanceView> listCoursePerformance(UUID professorId, UUID academicPeriodId);

    List<StudentCourseProgressView> listStudentCoursesProgress(UUID studentId);

    List<StudentActivityItemView> listStudentActivities(UUID studentId, UUID courseId, String status);

    List<StudentCourseAcademicResultView> listStudentCourseAcademicResults(UUID studentId, UUID courseId);

    List<UserReportRowView> listUsersForReport(String query, UserRole role, Boolean active);

    List<ActivityNoteReportRowView> listActivityNotesForReport(UUID activityId, UUID courseId, UUID studentId, String status);

    List<ExamNoteReportRowView> listExamNotesForReport(UUID evaluationId, UUID courseId, UUID studentId, String status);
}
