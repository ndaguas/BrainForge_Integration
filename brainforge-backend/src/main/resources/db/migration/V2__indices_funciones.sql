-- ============================================================
-- 2. ÍNDICES Y FUNCIONES
-- ============================================================

CREATE INDEX idx_departments_institution_id ON departments(institution_id);
CREATE INDEX idx_academic_periods_institution_id ON academic_periods(institution_id);
CREATE INDEX idx_users_institution_id ON users(institution_id);
CREATE INDEX idx_users_department_id ON users(department_id);
CREATE INDEX idx_app_settings_value_type ON app_settings(value_type);
CREATE INDEX idx_courses_academic_period_id ON courses(academic_period_id);
CREATE INDEX idx_courses_created_by ON courses(created_by);
CREATE INDEX idx_academic_periods_visible_active ON academic_periods(is_visible, is_active);
CREATE INDEX idx_notifications_user_unread ON notifications(user_id) WHERE is_read = FALSE;
CREATE INDEX idx_ai_models_active ON ai_models(is_active);
CREATE INDEX idx_ai_models_type ON ai_models(model_type);
CREATE INDEX idx_ai_models_created_by ON ai_models(created_by);
CREATE INDEX idx_modules_course_id ON course_modules(course_id);
CREATE INDEX idx_activities_module_id ON activities(module_id);
CREATE INDEX idx_practices_module_id ON practices(module_id);
CREATE INDEX idx_practices_ai_model_id ON practices(ai_model_id);
CREATE INDEX idx_module_access_student ON module_access(student_id);
CREATE INDEX idx_module_access_enabled ON module_access(student_id, enabled);
CREATE INDEX idx_module_access_enabled_by ON module_access(enabled_by);
CREATE INDEX idx_practice_access_student ON practice_access(student_id);
CREATE INDEX idx_practice_access_enabled ON practice_access(student_id, enabled);
CREATE INDEX idx_practice_access_enabled_by ON practice_access(enabled_by);
CREATE INDEX idx_evaluations_module_id ON evaluations(module_id);
CREATE INDEX idx_evaluations_created_by ON evaluations(created_by);
CREATE INDEX idx_evaluation_attempts_student ON evaluation_attempts(student_id);
CREATE INDEX idx_evaluation_attempts_evaluation ON evaluation_attempts(evaluation_id);
CREATE INDEX idx_progress_student ON user_progress(student_id);
CREATE INDEX idx_progress_activity ON user_progress(activity_id);
CREATE INDEX idx_course_students_student_id ON course_students(student_id);
CREATE INDEX idx_evaluation_allowed_students_student_id ON evaluation_allowed_students(student_id);
CREATE INDEX idx_activities_attempts_activity_id ON activities_attempts(activity_id);
CREATE INDEX idx_activities_attempts_student_id ON activities_attempts(student_id);
CREATE INDEX idx_otps_user_purpose ON otps(user_id, purpose);

CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION is_module_enabled(
    p_module_id UUID,
    p_student_id UUID
)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
AS $$
SELECT COALESCE(
               (
                   SELECT
                       ma.enabled
                           AND (ma.expires_at IS NULL OR ma.expires_at > CURRENT_TIMESTAMP)
                           AND (ma.disabled_at IS NULL OR ma.disabled_at > CURRENT_TIMESTAMP)
                   FROM module_access ma
                   WHERE ma.module_id = p_module_id
                     AND ma.student_id = p_student_id
               ),
               FALSE
       );
$$;

CREATE OR REPLACE FUNCTION is_practice_enabled(
    p_practice_id UUID,
    p_student_id UUID
)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
AS $$
SELECT COALESCE(
               (
                   SELECT
                       pa.enabled
                           AND (pa.expires_at IS NULL OR pa.expires_at > CURRENT_TIMESTAMP)
                           AND (pa.disabled_at IS NULL OR pa.disabled_at > CURRENT_TIMESTAMP)
                   FROM practice_access pa
                   WHERE pa.practice_id = p_practice_id
                     AND pa.student_id = p_student_id
               ),
               FALSE
       );
$$;

CREATE OR REPLACE FUNCTION set_module_access(
    p_module_id UUID,
    p_student_id UUID,
    p_enabled BOOLEAN,
    p_enabled_by UUID,
    p_expires_at TIMESTAMPTZ DEFAULT NULL,
    p_notes TEXT DEFAULT NULL
)
RETURNS UUID
LANGUAGE plpgsql
AS $$
DECLARE
v_id UUID;
BEGIN
INSERT INTO module_access (
    module_id,
    student_id,
    enabled,
    enabled_by,
    enabled_at,
    disabled_at,
    expires_at,
    notes
)
VALUES (
           p_module_id,
           p_student_id,
           p_enabled,
           p_enabled_by,
           CASE WHEN p_enabled THEN CURRENT_TIMESTAMP ELSE NULL END,
           CASE WHEN NOT p_enabled THEN CURRENT_TIMESTAMP ELSE NULL END,
           p_expires_at,
           p_notes
       )
    ON CONFLICT (module_id, student_id)
    DO UPDATE SET
    enabled = EXCLUDED.enabled,
               enabled_by = EXCLUDED.enabled_by,
               enabled_at = CASE
               WHEN EXCLUDED.enabled THEN CURRENT_TIMESTAMP
               ELSE module_access.enabled_at
END,
        disabled_at = CASE
            WHEN EXCLUDED.enabled THEN NULL
            ELSE CURRENT_TIMESTAMP
END,
        expires_at = EXCLUDED.expires_at,
        notes = EXCLUDED.notes,
        updated_at = CURRENT_TIMESTAMP
    RETURNING id INTO v_id;

RETURN v_id;
END;
$$;

CREATE OR REPLACE FUNCTION set_practice_access(
    p_practice_id UUID,
    p_student_id UUID,
    p_enabled BOOLEAN,
    p_enabled_by UUID,
    p_expires_at TIMESTAMPTZ DEFAULT NULL,
    p_notes TEXT DEFAULT NULL
)
RETURNS UUID
LANGUAGE plpgsql
AS $$
DECLARE
v_id UUID;
BEGIN
INSERT INTO practice_access (
    practice_id,
    student_id,
    enabled,
    enabled_by,
    enabled_at,
    disabled_at,
    expires_at,
    notes
)
VALUES (
           p_practice_id,
           p_student_id,
           p_enabled,
           p_enabled_by,
           CASE WHEN p_enabled THEN CURRENT_TIMESTAMP ELSE NULL END,
           CASE WHEN NOT p_enabled THEN CURRENT_TIMESTAMP ELSE NULL END,
           p_expires_at,
           p_notes
       )
    ON CONFLICT (practice_id, student_id)
    DO UPDATE SET
    enabled = EXCLUDED.enabled,
               enabled_by = EXCLUDED.enabled_by,
               enabled_at = CASE
               WHEN EXCLUDED.enabled THEN CURRENT_TIMESTAMP
               ELSE practice_access.enabled_at
END,
        disabled_at = CASE
            WHEN EXCLUDED.enabled THEN NULL
            ELSE CURRENT_TIMESTAMP
END,
        expires_at = EXCLUDED.expires_at,
        notes = EXCLUDED.notes,
        updated_at = CURRENT_TIMESTAMP
    RETURNING id INTO v_id;

RETURN v_id;
END;
$$;