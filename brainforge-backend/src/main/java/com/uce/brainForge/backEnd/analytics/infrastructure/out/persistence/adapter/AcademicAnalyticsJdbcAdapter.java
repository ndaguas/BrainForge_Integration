package com.uce.brainForge.backEnd.analytics.infrastructure.out.persistence.adapter;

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
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AcademicAnalyticsJdbcAdapter implements AcademicAnalyticsReadPort {

    private final NamedParameterJdbcTemplate jdbc;

    public AcademicAnalyticsJdbcAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean canUserManageCourse(UUID courseId, UUID userId) {
        String sql = """
                SELECT EXISTS(
                    SELECT 1 FROM brainforge.courses
                    WHERE id = :courseId AND (professor_id = :userId OR created_by = :userId)
                )
                """;
        Boolean exists = jdbc.queryForObject(sql,
                new MapSqlParameterSource("courseId", courseId).addValue("userId", userId),
                Boolean.class);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean courseExists(UUID courseId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM brainforge.courses WHERE id = :courseId)";
        Boolean exists = jdbc.queryForObject(sql, new MapSqlParameterSource("courseId", courseId), Boolean.class);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public GlobalAcademicSummaryView getGlobalSummary() {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM brainforge.institutions) AS total_universities,
                    (SELECT COUNT(*) FROM brainforge.institutions WHERE is_active = TRUE) AS active_universities,
                    (SELECT COUNT(*) FROM brainforge.users) AS total_users,
                    (SELECT COUNT(*) FROM brainforge.users WHERE role = 'student') AS total_students,
                    (SELECT COUNT(*) FROM brainforge.users WHERE role = 'professor') AS total_professors,
                    (SELECT COUNT(*) FROM brainforge.courses) AS total_courses,
                    (SELECT COUNT(*) FROM brainforge.courses WHERE is_active = TRUE) AS active_courses,
                    (SELECT COUNT(*) FROM brainforge.activities) AS total_activities,
                    (SELECT COUNT(*) FROM brainforge.evaluations) AS total_evaluations,
                    (SELECT COUNT(*) FROM brainforge.activities_attempts) AS total_activity_attempts,
                    (SELECT COUNT(*) FROM brainforge.evaluation_attempts) AS total_evaluation_attempts,
                    (SELECT ROUND(AVG(score), 2) FROM brainforge.activities_attempts WHERE score IS NOT NULL) AS avg_activity_score,
                    (SELECT ROUND(AVG(score), 2) FROM brainforge.evaluation_attempts WHERE score IS NOT NULL) AS avg_evaluation_score,
                    (SELECT ROUND(
                        CASE WHEN COUNT(ea.id) = 0 THEN 0
                             ELSE (COUNT(*) FILTER (WHERE ea.score >= e.passing_score) * 100.0 / COUNT(ea.id))
                        END, 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     WHERE ea.score IS NOT NULL) AS eval_pass_rate
                """;
        return jdbc.queryForObject(sql, new MapSqlParameterSource(), (rs, rowNum) -> new GlobalAcademicSummaryView(
                rs.getLong("total_universities"),
                rs.getLong("active_universities"),
                rs.getLong("total_users"),
                rs.getLong("total_students"),
                rs.getLong("total_professors"),
                rs.getLong("total_courses"),
                rs.getLong("active_courses"),
                rs.getLong("total_activities"),
                rs.getLong("total_evaluations"),
                rs.getLong("total_activity_attempts"),
                rs.getLong("total_evaluation_attempts"),
                rs.getBigDecimal("avg_activity_score"),
                rs.getBigDecimal("avg_evaluation_score"),
                rs.getBigDecimal("eval_pass_rate")
        ));
    }

    @Override
    public List<UniversityAcademicResultView> listUniversityAcademicResults(String query, Boolean active) {
        String pattern = toLikePattern(query);
        String sql = """
                SELECT
                    i.id AS institution_id,
                    i.name AS institution_name,
                    i.code AS institution_code,
                    i.campus,
                    i.city,
                    i.is_active,
                    (SELECT COUNT(*) FROM brainforge.departments d WHERE d.institution_id = i.id) AS total_departments,
                    (SELECT COUNT(*) FROM brainforge.courses c WHERE c.institution_id = i.id) AS total_courses,
                    (SELECT COUNT(*) FROM brainforge.users u WHERE u.institution_id = i.id AND u.role = 'professor') AS total_professors,
                    (SELECT COUNT(*) FROM brainforge.users u WHERE u.institution_id = i.id AND u.role = 'student') AS total_students,
                    (SELECT COUNT(aa.id)
                     FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     JOIN brainforge.courses c ON c.id = cm.course_id
                     WHERE c.institution_id = i.id) AS total_activity_attempts,
                    (SELECT COUNT(ea.id)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     JOIN brainforge.courses c ON c.id = cm.course_id
                     WHERE c.institution_id = i.id) AS total_evaluation_attempts,
                    (SELECT ROUND(AVG(aa.score), 2)
                     FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     JOIN brainforge.courses c ON c.id = cm.course_id
                     WHERE c.institution_id = i.id AND aa.score IS NOT NULL) AS avg_activity_score,
                    (SELECT ROUND(AVG(ea.score), 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     JOIN brainforge.courses c ON c.id = cm.course_id
                     WHERE c.institution_id = i.id AND ea.score IS NOT NULL) AS avg_evaluation_score,
                    (SELECT ROUND(
                        CASE WHEN COUNT(ea.id) = 0 THEN 0
                             ELSE (COUNT(*) FILTER (WHERE ea.score >= e.passing_score) * 100.0 / COUNT(ea.id))
                        END, 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     JOIN brainforge.courses c ON c.id = cm.course_id
                     WHERE c.institution_id = i.id AND ea.score IS NOT NULL) AS pass_rate_pct
                FROM brainforge.institutions i
                WHERE (CAST(:active AS boolean) IS NULL OR i.is_active = CAST(:active AS boolean))
                  AND (CAST(:pattern AS text) IS NULL
                       OR LOWER(i.name) LIKE CAST(:pattern AS text)
                       OR LOWER(COALESCE(i.code, '')) LIKE CAST(:pattern AS text)
                       OR LOWER(COALESCE(i.city, '')) LIKE CAST(:pattern AS text))
                ORDER BY i.name ASC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("active", active)
                .addValue("pattern", pattern);
        return jdbc.query(sql, params, this::mapUniversityResult);
    }

    @Override
    public Optional<UniversityAcademicResultView> findUniversityAcademicResult(UUID institutionId) {
        String sql = """
                SELECT
                    i.id AS institution_id,
                    i.name AS institution_name,
                    i.code AS institution_code,
                    i.campus,
                    i.city,
                    i.is_active,
                    (SELECT COUNT(*) FROM brainforge.departments d WHERE d.institution_id = i.id) AS total_departments,
                    (SELECT COUNT(*) FROM brainforge.courses c WHERE c.institution_id = i.id) AS total_courses,
                    (SELECT COUNT(*) FROM brainforge.users u WHERE u.institution_id = i.id AND u.role = 'professor') AS total_professors,
                    (SELECT COUNT(*) FROM brainforge.users u WHERE u.institution_id = i.id AND u.role = 'student') AS total_students,
                    (SELECT COUNT(aa.id)
                     FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     JOIN brainforge.courses c ON c.id = cm.course_id
                     WHERE c.institution_id = i.id) AS total_activity_attempts,
                    (SELECT COUNT(ea.id)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     JOIN brainforge.courses c ON c.id = cm.course_id
                     WHERE c.institution_id = i.id) AS total_evaluation_attempts,
                    (SELECT ROUND(AVG(aa.score), 2)
                     FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     JOIN brainforge.courses c ON c.id = cm.course_id
                     WHERE c.institution_id = i.id AND aa.score IS NOT NULL) AS avg_activity_score,
                    (SELECT ROUND(AVG(ea.score), 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     JOIN brainforge.courses c ON c.id = cm.course_id
                     WHERE c.institution_id = i.id AND ea.score IS NOT NULL) AS avg_evaluation_score,
                    (SELECT ROUND(
                        CASE WHEN COUNT(ea.id) = 0 THEN 0
                             ELSE (COUNT(*) FILTER (WHERE ea.score >= e.passing_score) * 100.0 / COUNT(ea.id))
                        END, 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     JOIN brainforge.courses c ON c.id = cm.course_id
                     WHERE c.institution_id = i.id AND ea.score IS NOT NULL) AS pass_rate_pct
                FROM brainforge.institutions i
                WHERE i.id = :institutionId
                """;
        List<UniversityAcademicResultView> list = jdbc.query(
                sql, new MapSqlParameterSource("institutionId", institutionId), this::mapUniversityResult);
        return list.stream().findFirst();
    }

    @Override
    public List<UniversityCourseAcademicResultView> listUniversityCourseResults(UUID institutionId,
                                                                                UUID academicPeriodId,
                                                                                String query,
                                                                                Boolean active) {
        String pattern = toLikePattern(query);
        String sql = """
                SELECT
                    c.id AS course_id,
                    c.code AS course_code,
                    c.title AS course_title,
                    c.paralelo,
                    c.institution_id,
                    i.name AS institution_name,
                    c.academic_period_id,
                    ap.name AS academic_period_name,
                    c.professor_id,
                    u.full_name AS professor_name,
                    c.is_active,
                    (SELECT COUNT(*) FROM brainforge.course_students cs WHERE cs.course_id = c.id) AS enrolled_students,
                    (SELECT COUNT(*) FROM brainforge.course_modules cm WHERE cm.course_id = c.id) AS total_modules,
                    (SELECT COUNT(a.id) FROM brainforge.activities a
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id) AS total_activities,
                    (SELECT COUNT(e.id) FROM brainforge.evaluations e
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = c.id) AS total_evaluations,
                    (SELECT ROUND(AVG(aa.score), 2)
                     FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id AND aa.score IS NOT NULL) AS avg_activity_score,
                    (SELECT ROUND(AVG(ea.score), 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = c.id AND ea.score IS NOT NULL) AS avg_evaluation_score,
                    (SELECT ROUND(
                        CASE WHEN COUNT(ea.id) = 0 THEN 0
                             ELSE (COUNT(*) FILTER (WHERE ea.score >= e.passing_score) * 100.0 / COUNT(ea.id))
                        END, 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = c.id AND ea.score IS NOT NULL) AS pass_rate_pct
                FROM brainforge.courses c
                LEFT JOIN brainforge.institutions i ON i.id = c.institution_id
                LEFT JOIN brainforge.academic_periods ap ON ap.id = c.academic_period_id
                LEFT JOIN brainforge.users u ON u.id = c.professor_id
                WHERE (CAST(:institutionId AS uuid) IS NULL OR c.institution_id = CAST(:institutionId AS uuid))
                  AND (CAST(:academicPeriodId AS uuid) IS NULL OR c.academic_period_id = CAST(:academicPeriodId AS uuid))
                  AND (CAST(:active AS boolean) IS NULL OR c.is_active = CAST(:active AS boolean))
                  AND (CAST(:pattern AS text) IS NULL
                       OR LOWER(c.title) LIKE CAST(:pattern AS text)
                       OR LOWER(c.code) LIKE CAST(:pattern AS text)
                       OR LOWER(c.paralelo) LIKE CAST(:pattern AS text))
                ORDER BY c.created_at DESC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("institutionId", institutionId)
                .addValue("academicPeriodId", academicPeriodId)
                .addValue("active", active)
                .addValue("pattern", pattern);
        return jdbc.query(sql, params, (rs, rowNum) -> new UniversityCourseAcademicResultView(
                rs.getObject("course_id", UUID.class),
                rs.getString("course_code"),
                rs.getString("course_title"),
                rs.getString("paralelo"),
                rs.getObject("institution_id", UUID.class),
                rs.getString("institution_name"),
                rs.getObject("academic_period_id", UUID.class),
                rs.getString("academic_period_name"),
                rs.getObject("professor_id", UUID.class),
                rs.getString("professor_name"),
                rs.getBoolean("is_active"),
                rs.getLong("enrolled_students"),
                rs.getLong("total_modules"),
                rs.getLong("total_activities"),
                rs.getLong("total_evaluations"),
                rs.getBigDecimal("avg_activity_score"),
                rs.getBigDecimal("avg_evaluation_score"),
                rs.getBigDecimal("pass_rate_pct")
        ));
    }

    @Override
    public Optional<CourseAcademicInfoView> findCourseAcademicInfo(UUID courseId) {
        String sql = """
                SELECT
                    c.id AS course_id,
                    c.code AS course_code,
                    c.title AS course_title,
                    c.paralelo,
                    ap.name AS academic_period_name,
                    u.full_name AS professor_name,
                    (SELECT COUNT(*) FROM brainforge.course_students cs WHERE cs.course_id = c.id) AS enrolled_students,
                    (SELECT COUNT(*) FROM brainforge.course_students cs WHERE cs.course_id = c.id AND cs.access_enabled = TRUE) AS active_students,
                    (SELECT COUNT(*) FROM brainforge.course_modules cm WHERE cm.course_id = c.id) AS total_modules,
                    (SELECT COUNT(a.id) FROM brainforge.activities a
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id) AS total_activities,
                    (SELECT COUNT(e.id) FROM brainforge.evaluations e
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = c.id) AS total_evaluations,
                    (SELECT COUNT(aa.id) FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id AND aa.estado_entrega <> 'pending') AS completed_activity_attempts,
                    (SELECT COUNT(ea.id) FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = c.id AND ea.estado_entrega <> 'pending') AS submitted_eval_attempts,
                    (SELECT ROUND(AVG(aa.score), 2) FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id AND aa.score IS NOT NULL) AS avg_activity_score,
                    (SELECT ROUND(AVG(ea.score), 2) FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = c.id AND ea.score IS NOT NULL) AS avg_evaluation_score,
                    (SELECT ROUND(AVG(up.progress_pct), 2) FROM brainforge.user_progress up
                     JOIN brainforge.activities a ON a.id = up.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id) AS avg_progress_pct,
                    (SELECT ROUND(
                        CASE WHEN COUNT(ea.id) = 0 THEN 0
                             ELSE (COUNT(*) FILTER (WHERE ea.score >= e.passing_score) * 100.0 / COUNT(ea.id))
                        END, 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = c.id AND ea.score IS NOT NULL) AS eval_pass_rate
                FROM brainforge.courses c
                LEFT JOIN brainforge.academic_periods ap ON ap.id = c.academic_period_id
                LEFT JOIN brainforge.users u ON u.id = c.professor_id
                WHERE c.id = :courseId
                """;
        List<CourseAcademicInfoView> list = jdbc.query(sql, new MapSqlParameterSource("courseId", courseId),
                (rs, rowNum) -> new CourseAcademicInfoView(
                        rs.getObject("course_id", UUID.class),
                        rs.getString("course_code"),
                        rs.getString("course_title"),
                        rs.getString("paralelo"),
                        rs.getString("academic_period_name"),
                        rs.getString("professor_name"),
                        rs.getLong("enrolled_students"),
                        rs.getLong("active_students"),
                        rs.getLong("total_modules"),
                        rs.getLong("total_activities"),
                        rs.getLong("total_evaluations"),
                        rs.getLong("completed_activity_attempts"),
                        rs.getLong("submitted_eval_attempts"),
                        rs.getBigDecimal("avg_activity_score"),
                        rs.getBigDecimal("avg_evaluation_score"),
                        rs.getBigDecimal("avg_progress_pct"),
                        rs.getBigDecimal("eval_pass_rate")
                ));
        return list.stream().findFirst();
    }

    @Override
    public List<StudentAcademicInfoView> listCourseStudentsAcademicInfo(UUID courseId, String query, Boolean accessEnabled) {
        String pattern = toLikePattern(query);
        String sql = """
                SELECT
                    cs.course_id,
                    c.title AS course_title,
                    cs.student_id,
                    u.full_name,
                    u.email,
                    cs.enrollment_number,
                    cs.access_enabled,
                    cs.enrolled_at,
                    (SELECT COUNT(DISTINCT up.activity_id)
                     FROM brainforge.user_progress up
                     JOIN brainforge.activities a ON a.id = up.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = cs.course_id AND up.student_id = cs.student_id AND up.status = 'completed') AS completed_activities,
                    (SELECT COUNT(a.id)
                     FROM brainforge.activities a
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = cs.course_id AND a.is_active = TRUE) AS total_activities,
                    (SELECT COALESCE(ROUND(AVG(up.progress_pct), 2), 0.00)
                     FROM brainforge.user_progress up
                     JOIN brainforge.activities a ON a.id = up.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = cs.course_id AND up.student_id = cs.student_id) AS avg_progress_pct,
                    (SELECT ROUND(AVG(aa.score), 2)
                     FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = cs.course_id AND aa.student_id = cs.student_id AND aa.score IS NOT NULL) AS avg_activity_score,
                    (SELECT COUNT(DISTINCT ea.evaluation_id)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = cs.course_id AND ea.student_id = cs.student_id AND ea.estado_entrega <> 'pending') AS completed_evaluations,
                    (SELECT COUNT(e.id)
                     FROM brainforge.evaluations e
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = cs.course_id AND e.is_active = TRUE) AS total_evaluations,
                    (SELECT ROUND(AVG(ea.score), 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = cs.course_id AND ea.student_id = cs.student_id AND ea.score IS NOT NULL) AS avg_evaluation_score,
                    (SELECT COUNT(DISTINCT ea.evaluation_id)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = cs.course_id AND ea.student_id = cs.student_id
                       AND ea.score IS NOT NULL AND ea.score >= e.passing_score) AS passed_evaluations
                FROM brainforge.course_students cs
                JOIN brainforge.courses c ON c.id = cs.course_id
                JOIN brainforge.users u ON u.id = cs.student_id
                WHERE cs.course_id = :courseId
                  AND (CAST(:accessEnabled AS boolean) IS NULL OR cs.access_enabled = CAST(:accessEnabled AS boolean))
                  AND (CAST(:pattern AS text) IS NULL
                       OR LOWER(u.full_name) LIKE CAST(:pattern AS text)
                       OR LOWER(u.email) LIKE CAST(:pattern AS text)
                       OR LOWER(cs.enrollment_number) LIKE CAST(:pattern AS text))
                ORDER BY u.full_name ASC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("courseId", courseId)
                .addValue("accessEnabled", accessEnabled)
                .addValue("pattern", pattern);
        return jdbc.query(sql, params, this::mapStudentAcademicInfo);
    }

    @Override
    public Optional<StudentAcademicInfoView> findStudentAcademicInfo(UUID courseId, UUID studentId) {
        String sql = """
                SELECT
                    cs.course_id,
                    c.title AS course_title,
                    cs.student_id,
                    u.full_name,
                    u.email,
                    cs.enrollment_number,
                    cs.access_enabled,
                    cs.enrolled_at,
                    (SELECT COUNT(DISTINCT up.activity_id)
                     FROM brainforge.user_progress up
                     JOIN brainforge.activities a ON a.id = up.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = cs.course_id AND up.student_id = cs.student_id AND up.status = 'completed') AS completed_activities,
                    (SELECT COUNT(a.id)
                     FROM brainforge.activities a
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = cs.course_id AND a.is_active = TRUE) AS total_activities,
                    (SELECT COALESCE(ROUND(AVG(up.progress_pct), 2), 0.00)
                     FROM brainforge.user_progress up
                     JOIN brainforge.activities a ON a.id = up.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = cs.course_id AND up.student_id = cs.student_id) AS avg_progress_pct,
                    (SELECT ROUND(AVG(aa.score), 2)
                     FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = cs.course_id AND aa.student_id = cs.student_id AND aa.score IS NOT NULL) AS avg_activity_score,
                    (SELECT COUNT(DISTINCT ea.evaluation_id)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = cs.course_id AND ea.student_id = cs.student_id AND ea.estado_entrega <> 'pending') AS completed_evaluations,
                    (SELECT COUNT(e.id)
                     FROM brainforge.evaluations e
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = cs.course_id AND e.is_active = TRUE) AS total_evaluations,
                    (SELECT ROUND(AVG(ea.score), 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = cs.course_id AND ea.student_id = cs.student_id AND ea.score IS NOT NULL) AS avg_evaluation_score,
                    (SELECT COUNT(DISTINCT ea.evaluation_id)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = cs.course_id AND ea.student_id = cs.student_id
                       AND ea.score IS NOT NULL AND ea.score >= e.passing_score) AS passed_evaluations
                FROM brainforge.course_students cs
                JOIN brainforge.courses c ON c.id = cs.course_id
                JOIN brainforge.users u ON u.id = cs.student_id
                WHERE cs.course_id = :courseId AND cs.student_id = :studentId
                """;
        List<StudentAcademicInfoView> list = jdbc.query(sql,
                new MapSqlParameterSource("courseId", courseId).addValue("studentId", studentId),
                this::mapStudentAcademicInfo);
        return list.stream().findFirst();
    }

    @Override
    public List<CoursePerformanceView> listCoursePerformance(UUID professorId, UUID academicPeriodId) {
        String sql = """
                SELECT
                    c.id AS course_id,
                    c.code AS course_code,
                    c.title AS course_title,
                    c.paralelo,
                    ap.name AS academic_period_name,
                    (SELECT COUNT(*) FROM brainforge.course_students cs WHERE cs.course_id = c.id) AS enrolled_students,
                    (SELECT COALESCE(ROUND(AVG(up.progress_pct), 2), 0.00)
                     FROM brainforge.user_progress up
                     JOIN brainforge.activities a ON a.id = up.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id) AS avg_progress_pct,
                    (SELECT ROUND(AVG(aa.score), 2)
                     FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id AND aa.score IS NOT NULL) AS avg_activity_score,
                    (SELECT ROUND(AVG(ea.score), 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = c.id AND ea.score IS NOT NULL) AS avg_evaluation_score,
                    (SELECT ROUND(
                        CASE WHEN COUNT(ea.id) = 0 THEN 0
                             ELSE (COUNT(*) FILTER (WHERE ea.score >= e.passing_score) * 100.0 / COUNT(ea.id))
                        END, 2)
                     FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = c.id AND ea.score IS NOT NULL) AS eval_pass_rate
                FROM brainforge.courses c
                LEFT JOIN brainforge.academic_periods ap ON ap.id = c.academic_period_id
                WHERE (CAST(:professorId AS uuid) IS NULL OR c.professor_id = CAST(:professorId AS uuid) OR c.created_by = CAST(:professorId AS uuid))
                  AND (CAST(:academicPeriodId AS uuid) IS NULL OR c.academic_period_id = CAST(:academicPeriodId AS uuid))
                ORDER BY c.created_at DESC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("professorId", professorId)
                .addValue("academicPeriodId", academicPeriodId);
        return jdbc.query(sql, params, (rs, rowNum) -> new CoursePerformanceView(
                rs.getObject("course_id", UUID.class),
                rs.getString("course_code"),
                rs.getString("course_title"),
                rs.getString("paralelo"),
                rs.getString("academic_period_name"),
                rs.getLong("enrolled_students"),
                rs.getBigDecimal("avg_progress_pct"),
                rs.getBigDecimal("avg_activity_score"),
                rs.getBigDecimal("avg_evaluation_score"),
                rs.getBigDecimal("eval_pass_rate")
        ));
    }

    @Override
    public List<StudentCourseProgressView> listStudentCoursesProgress(UUID studentId) {
        String sql = """
                SELECT
                    c.id AS course_id,
                    c.code AS course_code,
                    c.title AS course_title,
                    c.description,
                    c.paralelo,
                    ap.name AS academic_period_name,
                    u.full_name AS professor_name,
                    cs.access_enabled,
                    cs.enrolled_at,
                    (SELECT COUNT(*) FROM brainforge.course_modules cm WHERE cm.course_id = c.id AND cm.is_active = TRUE) AS total_modules,
                    (SELECT COUNT(*) FROM brainforge.student_module_access sma
                     WHERE sma.course_id = c.id AND sma.student_id = cs.student_id AND sma.currently_enabled = TRUE) AS enabled_modules,
                    (SELECT COUNT(a.id) FROM brainforge.activities a
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id AND a.is_active = TRUE) AS total_activities,
                    (SELECT COUNT(DISTINCT up.activity_id) FROM brainforge.user_progress up
                     JOIN brainforge.activities a ON a.id = up.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id AND up.student_id = cs.student_id AND up.status = 'completed') AS completed_activities,
                    (SELECT COALESCE(ROUND(AVG(up.progress_pct), 2), 0.00) FROM brainforge.user_progress up
                     JOIN brainforge.activities a ON a.id = up.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id AND up.student_id = cs.student_id) AS overall_progress_pct,
                    (SELECT ROUND(AVG(aa.score), 2) FROM brainforge.activities_attempts aa
                     JOIN brainforge.activities a ON a.id = aa.activity_id
                     JOIN brainforge.course_modules cm ON cm.id = a.module_id
                     WHERE cm.course_id = c.id AND aa.student_id = cs.student_id AND aa.score IS NOT NULL) AS avg_activity_score,
                    (SELECT ROUND(AVG(ea.score), 2) FROM brainforge.evaluation_attempts ea
                     JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                     JOIN brainforge.course_modules cm ON cm.id = e.module_id
                     WHERE cm.course_id = c.id AND ea.student_id = cs.student_id AND ea.score IS NOT NULL) AS avg_evaluation_score
                FROM brainforge.course_students cs
                JOIN brainforge.courses c ON c.id = cs.course_id
                LEFT JOIN brainforge.academic_periods ap ON ap.id = c.academic_period_id
                LEFT JOIN brainforge.users u ON u.id = c.professor_id
                WHERE cs.student_id = :studentId
                ORDER BY cs.enrolled_at DESC
                """;
        return jdbc.query(sql, new MapSqlParameterSource("studentId", studentId),
                (rs, rowNum) -> new StudentCourseProgressView(
                        rs.getObject("course_id", UUID.class),
                        rs.getString("course_code"),
                        rs.getString("course_title"),
                        rs.getString("description"),
                        rs.getString("paralelo"),
                        rs.getString("academic_period_name"),
                        rs.getString("professor_name"),
                        rs.getBoolean("access_enabled"),
                        rs.getObject("enrolled_at", OffsetDateTime.class),
                        rs.getLong("total_modules"),
                        rs.getLong("enabled_modules"),
                        rs.getLong("total_activities"),
                        rs.getLong("completed_activities"),
                        rs.getBigDecimal("overall_progress_pct"),
                        rs.getBigDecimal("avg_activity_score"),
                        rs.getBigDecimal("avg_evaluation_score")
                ));
    }

    @Override
    public List<StudentActivityItemView> listStudentActivities(UUID studentId, UUID courseId, String status) {
        String sql = """
                SELECT
                    a.id AS activity_id,
                    a.title AS activity_title,
                    cm.id AS module_id,
                    cm.title AS module_title,
                    c.id AS course_id,
                    c.title AS course_title,
                    a.duration_minutes,
                    a.closing_date,
                    a.max_attempts,
                    (SELECT COUNT(*) FROM brainforge.activities_attempts aa
                     WHERE aa.activity_id = a.id AND aa.student_id = :studentId) AS attempts_used,
                    COALESCE(up.status, 'not_started') AS progress_status,
                    COALESCE(up.progress_pct, 0.00) AS progress_pct,
                    (SELECT MAX(aa.score) FROM brainforge.activities_attempts aa
                     WHERE aa.activity_id = a.id AND aa.student_id = :studentId AND aa.score IS NOT NULL) AS best_score
                FROM brainforge.course_students cs
                JOIN brainforge.courses c ON c.id = cs.course_id AND c.is_active = TRUE
                JOIN brainforge.course_modules cm ON cm.course_id = c.id AND cm.is_active = TRUE
                JOIN brainforge.student_module_access sma
                     ON sma.module_id = cm.id AND sma.student_id = cs.student_id AND sma.currently_enabled = TRUE
                JOIN brainforge.activities a ON a.module_id = cm.id AND a.is_active = TRUE
                LEFT JOIN brainforge.user_progress up ON up.activity_id = a.id AND up.student_id = cs.student_id
                WHERE cs.student_id = :studentId
                  AND cs.access_enabled = TRUE
                  AND (CAST(:courseId AS uuid) IS NULL OR c.id = CAST(:courseId AS uuid))
                  AND (CAST(:status AS text) IS NULL OR COALESCE(up.status, 'not_started') = CAST(:status AS text))
                ORDER BY c.title ASC, cm.order_index ASC, a.order_index ASC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("studentId", studentId)
                .addValue("courseId", courseId)
                .addValue("status", status);
        return jdbc.query(sql, params, (rs, rowNum) -> new StudentActivityItemView(
                rs.getObject("activity_id", UUID.class),
                rs.getString("activity_title"),
                rs.getObject("module_id", UUID.class),
                rs.getString("module_title"),
                rs.getObject("course_id", UUID.class),
                rs.getString("course_title"),
                (Integer) rs.getObject("duration_minutes"),
                rs.getObject("closing_date", OffsetDateTime.class),
                rs.getInt("max_attempts"),
                rs.getLong("attempts_used"),
                rs.getString("progress_status"),
                rs.getBigDecimal("progress_pct"),
                rs.getBigDecimal("best_score")
        ));
    }

    @Override
    public List<StudentCourseAcademicResultView> listStudentCourseAcademicResults(UUID studentId, UUID courseId) {
        String sql = """
                SELECT
                    c.id AS course_id,
                    c.title AS course_title,
                    'ACTIVITY' AS item_type,
                    a.id AS item_id,
                    a.title AS item_title,
                    cm.id AS module_id,
                    cm.title AS module_title,
                    COUNT(aa.id) AS attempts_used,
                    a.max_attempts,
                    MAX(aa.score) AS best_score,
                    (SELECT aa2.score FROM brainforge.activities_attempts aa2
                     WHERE aa2.activity_id = a.id AND aa2.student_id = :studentId
                     ORDER BY aa2.attempt_number DESC LIMIT 1) AS latest_score,
                    CAST(NULL AS numeric(5,2)) AS passing_score,
                    CAST(NULL AS boolean) AS passed,
                    MAX(aa.completed_at) AS last_completed_at
                FROM brainforge.course_students cs
                JOIN brainforge.courses c ON c.id = cs.course_id
                JOIN brainforge.course_modules cm ON cm.course_id = c.id
                JOIN brainforge.activities a ON a.module_id = cm.id
                LEFT JOIN brainforge.activities_attempts aa ON aa.activity_id = a.id AND aa.student_id = cs.student_id
                WHERE cs.student_id = :studentId
                  AND (CAST(:courseId AS uuid) IS NULL OR c.id = CAST(:courseId AS uuid))
                GROUP BY c.id, c.title, a.id, a.title, cm.id, cm.title, a.max_attempts
                UNION ALL
                SELECT
                    c.id AS course_id,
                    c.title AS course_title,
                    'EVALUATION' AS item_type,
                    e.id AS item_id,
                    e.title AS item_title,
                    cm.id AS module_id,
                    cm.title AS module_title,
                    COUNT(ea.id) AS attempts_used,
                    e.max_attempts,
                    MAX(ea.score) AS best_score,
                    (SELECT ea2.score FROM brainforge.evaluation_attempts ea2
                     WHERE ea2.evaluation_id = e.id AND ea2.student_id = :studentId
                     ORDER BY ea2.attempt_number DESC LIMIT 1) AS latest_score,
                    e.passing_score,
                    CASE WHEN MAX(ea.score) IS NULL THEN NULL ELSE MAX(ea.score) >= e.passing_score END AS passed,
                    MAX(ea.completed_at) AS last_completed_at
                FROM brainforge.course_students cs
                JOIN brainforge.courses c ON c.id = cs.course_id
                JOIN brainforge.course_modules cm ON cm.course_id = c.id
                JOIN brainforge.evaluations e ON e.module_id = cm.id
                LEFT JOIN brainforge.evaluation_attempts ea ON ea.evaluation_id = e.id AND ea.student_id = cs.student_id
                WHERE cs.student_id = :studentId
                  AND (CAST(:courseId AS uuid) IS NULL OR c.id = CAST(:courseId AS uuid))
                GROUP BY c.id, c.title, e.id, e.title, cm.id, cm.title, e.max_attempts, e.passing_score
                ORDER BY course_title ASC, item_type ASC, item_title ASC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("studentId", studentId)
                .addValue("courseId", courseId);
        return jdbc.query(sql, params, (rs, rowNum) -> new StudentCourseAcademicResultView(
                rs.getObject("course_id", UUID.class),
                rs.getString("course_title"),
                rs.getString("item_type"),
                rs.getObject("item_id", UUID.class),
                rs.getString("item_title"),
                rs.getObject("module_id", UUID.class),
                rs.getString("module_title"),
                rs.getLong("attempts_used"),
                rs.getInt("max_attempts"),
                rs.getBigDecimal("best_score"),
                rs.getBigDecimal("latest_score"),
                rs.getBigDecimal("passing_score"),
                (Boolean) rs.getObject("passed"),
                rs.getObject("last_completed_at", OffsetDateTime.class)
        ));
    }

    @Override
    public List<UserReportRowView> listUsersForReport(String query, UserRole role, Boolean active) {
        String pattern = toLikePattern(query);
        String roleStr = role != null ? role.toDbValue() : null;
        String sql = """
                SELECT
                    u.id AS user_id,
                    u.full_name,
                    u.email,
                    u.role,
                    i.name AS institution_name,
                    d.name AS department_name,
                    u.is_active,
                    u.email_verified,
                    u.last_login,
                    u.created_at
                FROM brainforge.users u
                LEFT JOIN brainforge.institutions i ON i.id = u.institution_id
                LEFT JOIN brainforge.departments d ON d.id = u.department_id
                WHERE (CAST(:role AS text) IS NULL OR u.role = CAST(:role AS text))
                  AND (CAST(:active AS boolean) IS NULL OR u.is_active = CAST(:active AS boolean))
                  AND (CAST(:pattern AS text) IS NULL
                       OR LOWER(u.full_name) LIKE CAST(:pattern AS text)
                       OR LOWER(u.email) LIKE CAST(:pattern AS text))
                ORDER BY u.created_at DESC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("role", roleStr)
                .addValue("active", active)
                .addValue("pattern", pattern);
        return jdbc.query(sql, params, (rs, rowNum) -> new UserReportRowView(
                rs.getObject("user_id", UUID.class),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("role"),
                rs.getString("institution_name"),
                rs.getString("department_name"),
                rs.getBoolean("is_active"),
                rs.getBoolean("email_verified"),
                rs.getObject("last_login", OffsetDateTime.class),
                rs.getObject("created_at", OffsetDateTime.class)
        ));
    }

    @Override
    public List<ActivityNoteReportRowView> listActivityNotesForReport(UUID activityId,
                                                                      UUID courseId,
                                                                      UUID studentId,
                                                                      String status) {
        String sql = """
                SELECT
                    aa.id AS attempt_id,
                    aa.activity_id,
                    a.title AS activity_title,
                    c.title AS course_title,
                    aa.student_id,
                    u.full_name AS student_name,
                    u.email AS student_email,
                    aa.attempt_number,
                    aa.estado_entrega,
                    aa.score,
                    aa.correct_count,
                    aa.total_count,
                    aa.started_at,
                    aa.completed_at
                FROM brainforge.activities_attempts aa
                JOIN brainforge.activities a ON a.id = aa.activity_id
                JOIN brainforge.course_modules cm ON cm.id = a.module_id
                JOIN brainforge.courses c ON c.id = cm.course_id
                JOIN brainforge.users u ON u.id = aa.student_id
                WHERE (CAST(:activityId AS uuid) IS NULL OR aa.activity_id = CAST(:activityId AS uuid))
                  AND (CAST(:courseId AS uuid) IS NULL OR c.id = CAST(:courseId AS uuid))
                  AND (CAST(:studentId AS uuid) IS NULL OR aa.student_id = CAST(:studentId AS uuid))
                  AND (CAST(:status AS text) IS NULL OR aa.estado_entrega = CAST(:status AS text))
                ORDER BY c.title ASC, a.title ASC, u.full_name ASC, aa.attempt_number ASC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("activityId", activityId)
                .addValue("courseId", courseId)
                .addValue("studentId", studentId)
                .addValue("status", status);
        return jdbc.query(sql, params, (rs, rowNum) -> new ActivityNoteReportRowView(
                rs.getObject("attempt_id", UUID.class),
                rs.getObject("activity_id", UUID.class),
                rs.getString("activity_title"),
                rs.getString("course_title"),
                rs.getObject("student_id", UUID.class),
                rs.getString("student_name"),
                rs.getString("student_email"),
                rs.getInt("attempt_number"),
                rs.getString("estado_entrega"),
                rs.getBigDecimal("score"),
                rs.getInt("correct_count"),
                rs.getInt("total_count"),
                rs.getObject("started_at", OffsetDateTime.class),
                rs.getObject("completed_at", OffsetDateTime.class)
        ));
    }

    @Override
    public List<ExamNoteReportRowView> listExamNotesForReport(UUID evaluationId,
                                                              UUID courseId,
                                                              UUID studentId,
                                                              String status) {
        String sql = """
                SELECT
                    ea.id AS attempt_id,
                    ea.evaluation_id,
                    e.title AS evaluation_title,
                    c.title AS course_title,
                    ea.student_id,
                    u.full_name AS student_name,
                    u.email AS student_email,
                    ea.attempt_number,
                    ea.estado_entrega,
                    ea.score,
                    e.passing_score,
                    (ea.score IS NOT NULL AND ea.score >= e.passing_score) AS passed,
                    ea.correct_count,
                    ea.total_count,
                    ea.time_spent_seconds,
                    ea.started_at,
                    ea.completed_at
                FROM brainforge.evaluation_attempts ea
                JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
                JOIN brainforge.course_modules cm ON cm.id = e.module_id
                JOIN brainforge.courses c ON c.id = cm.course_id
                JOIN brainforge.users u ON u.id = ea.student_id
                WHERE (CAST(:evaluationId AS uuid) IS NULL OR ea.evaluation_id = CAST(:evaluationId AS uuid))
                  AND (CAST(:courseId AS uuid) IS NULL OR c.id = CAST(:courseId AS uuid))
                  AND (CAST(:studentId AS uuid) IS NULL OR ea.student_id = CAST(:studentId AS uuid))
                  AND (CAST(:status AS text) IS NULL OR ea.estado_entrega = CAST(:status AS text))
                ORDER BY c.title ASC, e.title ASC, u.full_name ASC, ea.attempt_number ASC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("evaluationId", evaluationId)
                .addValue("courseId", courseId)
                .addValue("studentId", studentId)
                .addValue("status", status);
        return jdbc.query(sql, params, (rs, rowNum) -> new ExamNoteReportRowView(
                rs.getObject("attempt_id", UUID.class),
                rs.getObject("evaluation_id", UUID.class),
                rs.getString("evaluation_title"),
                rs.getString("course_title"),
                rs.getObject("student_id", UUID.class),
                rs.getString("student_name"),
                rs.getString("student_email"),
                rs.getInt("attempt_number"),
                rs.getString("estado_entrega"),
                rs.getBigDecimal("score"),
                rs.getBigDecimal("passing_score"),
                rs.getBoolean("passed"),
                rs.getInt("correct_count"),
                rs.getInt("total_count"),
                (Integer) rs.getObject("time_spent_seconds"),
                rs.getObject("started_at", OffsetDateTime.class),
                rs.getObject("completed_at", OffsetDateTime.class)
        ));
    }

    private UniversityAcademicResultView mapUniversityResult(ResultSet rs, int rowNum) throws SQLException {
        return new UniversityAcademicResultView(
                rs.getObject("institution_id", UUID.class),
                rs.getString("institution_name"),
                rs.getString("institution_code"),
                rs.getString("campus"),
                rs.getString("city"),
                rs.getBoolean("is_active"),
                rs.getLong("total_departments"),
                rs.getLong("total_courses"),
                rs.getLong("total_professors"),
                rs.getLong("total_students"),
                rs.getLong("total_activity_attempts"),
                rs.getLong("total_evaluation_attempts"),
                rs.getBigDecimal("avg_activity_score"),
                rs.getBigDecimal("avg_evaluation_score"),
                rs.getBigDecimal("pass_rate_pct")
        );
    }

    private StudentAcademicInfoView mapStudentAcademicInfo(ResultSet rs, int rowNum) throws SQLException {
        return new StudentAcademicInfoView(
                rs.getObject("course_id", UUID.class),
                rs.getString("course_title"),
                rs.getObject("student_id", UUID.class),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("enrollment_number"),
                rs.getBoolean("access_enabled"),
                rs.getObject("enrolled_at", OffsetDateTime.class),
                rs.getLong("completed_activities"),
                rs.getLong("total_activities"),
                rs.getBigDecimal("avg_progress_pct"),
                rs.getBigDecimal("avg_activity_score"),
                rs.getLong("completed_evaluations"),
                rs.getLong("total_evaluations"),
                rs.getBigDecimal("avg_evaluation_score"),
                rs.getLong("passed_evaluations")
        );
    }

    private String toLikePattern(String query) {
        return (query != null && !query.isBlank())
                ? "%" + query.trim().toLowerCase(Locale.ROOT) + "%"
                : null;
    }
}
