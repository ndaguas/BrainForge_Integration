-- ============================================================
-- BrainForge - Esquema Inicial Consolidado (V1)
-- ============================================================

-- ============================================================
-- 1. EXTENSIONES
-- ============================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ============================================================
-- 2. TABLAS
-- ============================================================

-- ------------------------------------------------------------
-- 2.1. Organización y Usuarios
-- ------------------------------------------------------------

CREATE TABLE institutions (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              name VARCHAR(200) NOT NULL,
                              code VARCHAR(50),
                              campus VARCHAR(160) NOT NULL DEFAULT '',
                              country VARCHAR(100),
                              city VARCHAR(100),
                              is_active BOOLEAN NOT NULL DEFAULT TRUE,
                              created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                              CONSTRAINT uq_institutions_name UNIQUE (name),
                              CONSTRAINT uq_institutions_code UNIQUE (code)
);

CREATE TABLE departments (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             institution_id UUID NOT NULL,
                             name VARCHAR(150) NOT NULL,
                             code VARCHAR(50),
                             responsible VARCHAR(150),
                             is_active BOOLEAN NOT NULL DEFAULT TRUE,
                             created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                             CONSTRAINT fk_departments_institution
                                 FOREIGN KEY (institution_id) REFERENCES institutions(id)
                                     ON UPDATE CASCADE ON DELETE RESTRICT,
                             CONSTRAINT uq_departments_institution_name UNIQUE (institution_id, name)
);

CREATE TABLE academic_periods (
                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                  institution_id UUID,
                                  code VARCHAR(50) NOT NULL,
                                  name VARCHAR(150) NOT NULL,
                                  start_date DATE NOT NULL,
                                  end_date DATE NOT NULL,
                                  is_visible BOOLEAN NOT NULL DEFAULT TRUE,
                                  is_active BOOLEAN NOT NULL DEFAULT TRUE,
                                  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                  CONSTRAINT fk_academic_periods_institution
                                      FOREIGN KEY (institution_id) REFERENCES institutions(id)
                                          ON UPDATE CASCADE ON DELETE RESTRICT,
                                  CONSTRAINT uq_academic_periods_code UNIQUE (code),
                                  CONSTRAINT ck_academic_periods_dates CHECK (end_date >= start_date)
);

CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       email VARCHAR(255) NOT NULL,
                       password_hash TEXT NOT NULL,
                       full_name VARCHAR(150) NOT NULL,
                       role VARCHAR(20) NOT NULL DEFAULT 'student',
                       institution_id UUID,
                       department_id UUID,
                       foto_perfil TEXT,
                       birth_date DATE,
                       genero VARCHAR(30),
                       is_active BOOLEAN NOT NULL DEFAULT TRUE,
                       email_verified BOOLEAN NOT NULL DEFAULT FALSE,
                       password_change_required BOOLEAN NOT NULL DEFAULT FALSE,
                       last_login TIMESTAMPTZ,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT fk_users_institution
                           FOREIGN KEY (institution_id) REFERENCES institutions(id)
                               ON UPDATE CASCADE ON DELETE SET NULL,
                       CONSTRAINT fk_users_department
                           FOREIGN KEY (department_id) REFERENCES departments(id)
                               ON UPDATE CASCADE ON DELETE SET NULL,
                       CONSTRAINT uq_users_email UNIQUE (email),
                       CONSTRAINT ck_users_role CHECK (role IN ('student', 'professor', 'admin'))
);

CREATE TABLE user_preferences (
                                  user_id UUID PRIMARY KEY,
                                  preferences JSONB NOT NULL DEFAULT '{}'::jsonb,
                                  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                  CONSTRAINT fk_user_preferences_user
                                      FOREIGN KEY (user_id) REFERENCES users(id)
                                          ON UPDATE CASCADE ON DELETE CASCADE,
                                  CONSTRAINT ck_user_preferences_json_object
                                      CHECK (jsonb_typeof(preferences) = 'object')
);

CREATE TABLE access_requests (
                                 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 user_id UUID NOT NULL,
                                 institution_id UUID NOT NULL,
                                 department_id UUID,
                                 status VARCHAR(20) NOT NULL DEFAULT 'pending',
                                 terms_accepted_at TIMESTAMPTZ,
                                 decided_by UUID,
                                 decided_at TIMESTAMPTZ,
                                 decision_note TEXT NOT NULL DEFAULT '',
                                 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT uq_access_requests_user UNIQUE (user_id),
                                 CONSTRAINT fk_access_requests_user
                                     FOREIGN KEY (user_id) REFERENCES users(id)
                                         ON UPDATE CASCADE ON DELETE CASCADE,
                                 CONSTRAINT fk_access_requests_institution
                                     FOREIGN KEY (institution_id) REFERENCES institutions(id)
                                         ON UPDATE CASCADE ON DELETE RESTRICT,
                                 CONSTRAINT fk_access_requests_department
                                     FOREIGN KEY (department_id) REFERENCES departments(id)
                                         ON UPDATE CASCADE ON DELETE SET NULL,
                                 CONSTRAINT fk_access_requests_decided_by
                                     FOREIGN KEY (decided_by) REFERENCES users(id)
                                         ON UPDATE CASCADE ON DELETE SET NULL,
                                 CONSTRAINT ck_access_requests_status CHECK (status IN ('pending', 'approved', 'rejected'))
);

CREATE TABLE otps (
                      id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                      user_id UUID NOT NULL,
                      code VARCHAR(200) NOT NULL,
                      purpose VARCHAR(30) NOT NULL,
                      expires_at TIMESTAMPTZ NOT NULL,
                      used BOOLEAN NOT NULL DEFAULT FALSE,
                      attempts INTEGER NOT NULL DEFAULT 0,
                      created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                      updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                      CONSTRAINT fk_otps_user
                          FOREIGN KEY (user_id) REFERENCES users(id)
                              ON UPDATE CASCADE ON DELETE CASCADE,
                      CONSTRAINT ck_otps_attempts CHECK (attempts >= 0)
);

CREATE TABLE notifications (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               user_id UUID NOT NULL,
                               title VARCHAR(200) NOT NULL,
                               message TEXT NOT NULL,
                               type VARCHAR(50) NOT NULL DEFAULT 'system',
                               is_read BOOLEAN NOT NULL DEFAULT FALSE,
                               read_at TIMESTAMPTZ,
                               metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
                               source_key TEXT,
                               created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               CONSTRAINT fk_notifications_user
                                   FOREIGN KEY (user_id) REFERENCES users(id)
                                       ON UPDATE CASCADE ON DELETE CASCADE,
                               CONSTRAINT uq_web_notification_source UNIQUE (user_id, source_key),
                               CONSTRAINT ck_notifications_type
                                   CHECK (type IN ('course', 'evaluation', 'module_access', 'system'))
);

CREATE TABLE app_settings (
                              key VARCHAR(150) PRIMARY KEY,
                              value JSONB NOT NULL DEFAULT 'null'::jsonb,
                              value_type VARCHAR(30) NOT NULL DEFAULT 'json',
                              created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- 2.2. Modelos de IA y Estructura Académica
-- ------------------------------------------------------------

CREATE TABLE ai_models (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           name VARCHAR(150) NOT NULL,
                           model_type VARCHAR(50) NOT NULL,
                           version VARCHAR(50) NOT NULL,
                           framework VARCHAR(80),
                           description TEXT,
                           artifact_uri TEXT,
                           artifact_hash VARCHAR(128),
                           configuration JSONB NOT NULL DEFAULT '{}'::jsonb,
                           metrics JSONB NOT NULL DEFAULT '{}'::jsonb,
                           is_active BOOLEAN NOT NULL DEFAULT FALSE,
                           created_by UUID NOT NULL,
                           created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT fk_ai_models_creator
                               FOREIGN KEY (created_by) REFERENCES users(id)
                                   ON UPDATE CASCADE ON DELETE RESTRICT,
                           CONSTRAINT uq_ai_models_name_version UNIQUE (name, version),
                           CONSTRAINT ck_ai_models_type CHECK (model_type IN ('vision', 'classification', 'detection', 'tutor'))
);

CREATE TABLE courses (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         title VARCHAR(200) NOT NULL,
                         description TEXT,
                         academic_period_id UUID NOT NULL,
                         institution_id UUID,
                         department_id UUID,
                         professor_id UUID,
                         created_by UUID NOT NULL,
                         paralelo VARCHAR(100) NOT NULL,
                         is_active BOOLEAN NOT NULL DEFAULT TRUE,
                         code VARCHAR(50) NOT NULL,
                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT uq_courses_code UNIQUE (code),
                         CONSTRAINT fk_courses_academic_period
                             FOREIGN KEY (academic_period_id) REFERENCES academic_periods(id)
                                 ON UPDATE CASCADE ON DELETE RESTRICT,
                         CONSTRAINT fk_courses_institution
                             FOREIGN KEY (institution_id) REFERENCES institutions(id)
                                 ON UPDATE CASCADE ON DELETE RESTRICT,
                         CONSTRAINT fk_courses_department
                             FOREIGN KEY (department_id) REFERENCES departments(id)
                                 ON UPDATE CASCADE ON DELETE SET NULL,
                         CONSTRAINT fk_courses_professor
                             FOREIGN KEY (professor_id) REFERENCES users(id)
                                 ON UPDATE CASCADE ON DELETE SET NULL,
                         CONSTRAINT fk_courses_creator
                             FOREIGN KEY (created_by) REFERENCES users(id)
                                 ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE course_modules (
                                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                course_id UUID NOT NULL,
                                module_key VARCHAR(120),
                                title VARCHAR(200) NOT NULL,
                                description TEXT,
                                order_index INTEGER NOT NULL DEFAULT 0,
                                disponibilidad_tecnica VARCHAR(100) NOT NULL,
                                is_active BOOLEAN NOT NULL DEFAULT TRUE,
                                created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                CONSTRAINT fk_modules_course
                                    FOREIGN KEY (course_id) REFERENCES courses(id)
                                        ON UPDATE CASCADE ON DELETE CASCADE,
                                CONSTRAINT uq_modules_course_order UNIQUE (course_id, order_index),
                                CONSTRAINT uq_web_course_module_key UNIQUE (course_id, module_key),
                                CONSTRAINT ck_modules_order CHECK (order_index >= 0)
);

CREATE TABLE course_students (
                                 course_id UUID NOT NULL,
                                 student_id UUID NOT NULL,
                                 enrollment_number VARCHAR(80) NOT NULL DEFAULT ('BF-' || gen_random_uuid()::text),
                                 access_enabled BOOLEAN NOT NULL DEFAULT TRUE,
                                 enrolled_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT pk_course_students PRIMARY KEY (course_id, student_id),
                                 CONSTRAINT uq_course_students_enrollment_number UNIQUE (enrollment_number),
                                 CONSTRAINT fk_course_students_course
                                     FOREIGN KEY (course_id) REFERENCES courses(id)
                                         ON UPDATE CASCADE ON DELETE CASCADE,
                                 CONSTRAINT fk_course_students_student
                                     FOREIGN KEY (student_id) REFERENCES users(id)
                                         ON UPDATE CASCADE ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- 2.3. Contenidos: Actividades, Prácticas y Evaluaciones
-- ------------------------------------------------------------

CREATE TABLE activities (
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            module_id UUID NOT NULL,
                            title VARCHAR(200) NOT NULL,
                            instructions TEXT,
                            questions JSONB NOT NULL DEFAULT '[]'::jsonb,
                            order_index INTEGER NOT NULL DEFAULT 0,
                            duration_minutes INTEGER,
                            closing_date TIMESTAMPTZ,
                            max_attempts INTEGER NOT NULL DEFAULT 1,
                            is_active BOOLEAN NOT NULL DEFAULT TRUE,
                            created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT fk_activities_module
                                FOREIGN KEY (module_id) REFERENCES course_modules(id)
                                    ON UPDATE CASCADE ON DELETE CASCADE,
                            CONSTRAINT uq_activities_module_order UNIQUE (module_id, order_index),
                            CONSTRAINT ck_activities_order CHECK (order_index >= 0),
                            CONSTRAINT ck_activities_max_attempts CHECK (max_attempts >= 0),
                            CONSTRAINT ck_activities_questions_array CHECK (jsonb_typeof(questions) = 'array')
);

CREATE TABLE practices (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           module_id UUID NOT NULL,
                           title VARCHAR(200) NOT NULL,
                           description TEXT,
                           practice_type VARCHAR(50) NOT NULL DEFAULT 'interactive',
                           ai_model_id UUID,
                           instructions TEXT,
                           content JSONB NOT NULL DEFAULT '{}'::jsonb,
                           order_index INTEGER NOT NULL DEFAULT 0,
                           is_active BOOLEAN NOT NULL DEFAULT TRUE,
                           created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT fk_practices_module
                               FOREIGN KEY (module_id) REFERENCES course_modules(id)
                                   ON UPDATE CASCADE ON DELETE CASCADE,
                           CONSTRAINT fk_practices_ai_model
                               FOREIGN KEY (ai_model_id) REFERENCES ai_models(id)
                                   ON UPDATE CASCADE ON DELETE SET NULL,
                           CONSTRAINT uq_practices_module_order UNIQUE (module_id, order_index),
                           CONSTRAINT ck_practices_order CHECK (order_index >= 0)
);

CREATE TABLE evaluations (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             module_id UUID NOT NULL,
                             title VARCHAR(200) NOT NULL,
                             instructions TEXT,
                             questions JSONB NOT NULL DEFAULT '[]'::jsonb,
                             passing_score NUMERIC(5,2) NOT NULL DEFAULT 60.00,
                             lock_labels BOOLEAN NOT NULL DEFAULT FALSE,
                             created_by UUID NOT NULL,
                             is_active BOOLEAN NOT NULL DEFAULT TRUE,
                             max_attempts INTEGER NOT NULL DEFAULT 1,
                             duration_minutes INTEGER,
                             revision INTEGER NOT NULL DEFAULT 1,
                             code VARCHAR(50),
                             access_code VARCHAR(100),
                             require_access_code BOOLEAN NOT NULL DEFAULT FALSE,
                             pin_code VARCHAR(50),
                             closing_date TIMESTAMPTZ,
                             created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                             CONSTRAINT uq_evaluations_code UNIQUE (code),
                             CONSTRAINT fk_evaluations_module
                                 FOREIGN KEY (module_id) REFERENCES course_modules(id)
                                     ON UPDATE CASCADE ON DELETE CASCADE,
                             CONSTRAINT fk_evaluations_creator
                                 FOREIGN KEY (created_by) REFERENCES users(id)
                                     ON UPDATE CASCADE ON DELETE RESTRICT,
                             CONSTRAINT ck_evaluations_passing_score CHECK (passing_score >= 0 AND passing_score <= 100),
                             CONSTRAINT ck_evaluations_max_attempts CHECK (max_attempts >= 0),
                             CONSTRAINT ck_evaluations_duration CHECK (duration_minutes IS NULL OR duration_minutes > 0),
                             CONSTRAINT ck_evaluations_questions_array CHECK (jsonb_typeof(questions) = 'array')
);

CREATE TABLE evaluation_questions (
                                      id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                      evaluation_id UUID NOT NULL,
                                      revision INTEGER NOT NULL DEFAULT 1,
                                      question_key VARCHAR(100),
                                      prompt TEXT NOT NULL,
                                      points NUMERIC(6,2) NOT NULL DEFAULT 1.00,
                                      order_index INTEGER NOT NULL DEFAULT 0,
                                      metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
                                      created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                      CONSTRAINT fk_eval_questions_evaluation
                                          FOREIGN KEY (evaluation_id) REFERENCES evaluations(id)
                                              ON UPDATE CASCADE ON DELETE CASCADE,
                                      CONSTRAINT uq_eval_questions_revision_order UNIQUE (evaluation_id, revision, order_index),
                                      CONSTRAINT ck_eval_questions_points CHECK (points > 0),
                                      CONSTRAINT ck_eval_questions_order CHECK (order_index >= 0),
                                      CONSTRAINT ck_web_question_metadata CHECK (jsonb_typeof(metadata) = 'object')
);

CREATE TABLE evaluation_question_options (
                                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                             question_id UUID NOT NULL,
                                             option_key VARCHAR(100) NOT NULL,
                                             option_text TEXT NOT NULL,
                                             is_correct BOOLEAN NOT NULL DEFAULT FALSE,
                                             order_index INTEGER NOT NULL DEFAULT 0,

                                             CONSTRAINT fk_eval_options_question
                                                 FOREIGN KEY (question_id) REFERENCES evaluation_questions(id)
                                                     ON UPDATE CASCADE ON DELETE CASCADE,
                                             CONSTRAINT uq_eval_options_key UNIQUE (question_id, option_key),
                                             CONSTRAINT uq_eval_options_order UNIQUE (question_id, order_index),
                                             CONSTRAINT ck_eval_options_order CHECK (order_index >= 0)
);

-- ------------------------------------------------------------
-- 2.4. Control de Acceso
-- ------------------------------------------------------------

CREATE TABLE module_access (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               module_id UUID NOT NULL,
                               student_id UUID NOT NULL,
                               enabled BOOLEAN NOT NULL DEFAULT FALSE,
                               enabled_by UUID NOT NULL,
                               enabled_at TIMESTAMPTZ,
                               disabled_at TIMESTAMPTZ,
                               expires_at TIMESTAMPTZ,
                               notes TEXT,
                               created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               CONSTRAINT fk_module_access_module
                                   FOREIGN KEY (module_id) REFERENCES course_modules(id)
                                       ON UPDATE CASCADE ON DELETE CASCADE,
                               CONSTRAINT fk_module_access_student
                                   FOREIGN KEY (student_id) REFERENCES users(id)
                                       ON UPDATE CASCADE ON DELETE CASCADE,
                               CONSTRAINT fk_module_access_enabled_by
                                   FOREIGN KEY (enabled_by) REFERENCES users(id)
                                       ON UPDATE CASCADE ON DELETE RESTRICT,
                               CONSTRAINT uq_module_access UNIQUE (module_id, student_id),
                               CONSTRAINT ck_module_access_dates
                                   CHECK (disabled_at IS NULL OR enabled_at IS NULL OR disabled_at >= enabled_at),
                               CONSTRAINT ck_module_access_expiration
                                   CHECK (expires_at IS NULL OR enabled_at IS NULL OR expires_at >= enabled_at)
);

CREATE TABLE practice_access (
                                 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 practice_id UUID NOT NULL,
                                 student_id UUID NOT NULL,
                                 enabled BOOLEAN NOT NULL DEFAULT FALSE,
                                 enabled_by UUID NOT NULL,
                                 enabled_at TIMESTAMPTZ,
                                 disabled_at TIMESTAMPTZ,
                                 expires_at TIMESTAMPTZ,
                                 notes TEXT,
                                 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT fk_practice_access_practice
                                     FOREIGN KEY (practice_id) REFERENCES practices(id)
                                         ON UPDATE CASCADE ON DELETE CASCADE,
                                 CONSTRAINT fk_practice_access_student
                                     FOREIGN KEY (student_id) REFERENCES users(id)
                                         ON UPDATE CASCADE ON DELETE CASCADE,
                                 CONSTRAINT fk_practice_access_enabled_by
                                     FOREIGN KEY (enabled_by) REFERENCES users(id)
                                         ON UPDATE CASCADE ON DELETE RESTRICT,
                                 CONSTRAINT uq_practice_access UNIQUE (practice_id, student_id),
                                 CONSTRAINT ck_practice_access_dates
                                     CHECK (disabled_at IS NULL OR enabled_at IS NULL OR disabled_at >= enabled_at),
                                 CONSTRAINT ck_practice_access_expiration
                                     CHECK (expires_at IS NULL OR enabled_at IS NULL OR expires_at >= enabled_at)
);

CREATE TABLE evaluation_allowed_students (
                                             evaluation_id UUID NOT NULL,
                                             student_id UUID NOT NULL,
                                             joined_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                             CONSTRAINT pk_evaluation_allowed_students PRIMARY KEY (evaluation_id, student_id),
                                             CONSTRAINT fk_evaluation_allowed_evaluation
                                                 FOREIGN KEY (evaluation_id) REFERENCES evaluations(id)
                                                     ON UPDATE CASCADE ON DELETE CASCADE,
                                             CONSTRAINT fk_evaluation_allowed_student
                                                 FOREIGN KEY (student_id) REFERENCES users(id)
                                                     ON UPDATE CASCADE ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- 2.5. Progreso e Intentos
-- ------------------------------------------------------------

CREATE TABLE user_progress (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               student_id UUID NOT NULL,
                               activity_id UUID NOT NULL,
                               status VARCHAR(20) NOT NULL DEFAULT 'not_started',
                               progress_pct NUMERIC(5,2) NOT NULL DEFAULT 0.00,
                               last_accessed_at TIMESTAMPTZ,
                               completed_at TIMESTAMPTZ,
                               updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               CONSTRAINT fk_progress_student
                                   FOREIGN KEY (student_id) REFERENCES users(id)
                                       ON UPDATE CASCADE ON DELETE CASCADE,
                               CONSTRAINT fk_progress_activity
                                   FOREIGN KEY (activity_id) REFERENCES activities(id)
                                       ON UPDATE CASCADE ON DELETE CASCADE,
                               CONSTRAINT uq_progress_student_activity UNIQUE (student_id, activity_id),
                               CONSTRAINT ck_progress_status CHECK (status IN ('not_started', 'in_progress', 'completed')),
                               CONSTRAINT ck_progress_pct CHECK (progress_pct >= 0 AND progress_pct <= 100)
);

CREATE TABLE activities_attempts (
                                     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                     activity_id UUID NOT NULL,
                                     student_id UUID NOT NULL,
                                     attempt_number INTEGER NOT NULL DEFAULT 1,
                                     progress_data JSONB NOT NULL DEFAULT '{}'::jsonb,
                                     estado_entrega VARCHAR(50) NOT NULL,
                                     max_attempts INTEGER NOT NULL DEFAULT 1,
                                     score NUMERIC(5,2),
                                     correct_count INTEGER NOT NULL DEFAULT 0,
                                     total_count INTEGER NOT NULL DEFAULT 0,
                                     started_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     completed_at TIMESTAMPTZ,
                                     updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     CONSTRAINT fk_activities_attempts_activity
                                         FOREIGN KEY (activity_id) REFERENCES activities(id)
                                             ON UPDATE CASCADE ON DELETE CASCADE,
                                     CONSTRAINT fk_activities_attempts_student
                                         FOREIGN KEY (student_id) REFERENCES users(id)
                                             ON UPDATE CASCADE ON DELETE CASCADE,
                                     CONSTRAINT uq_web_activity_attempt UNIQUE (activity_id, student_id, attempt_number),
                                     CONSTRAINT ck_activities_attempts_attempt_number CHECK (attempt_number > 0),
                                     CONSTRAINT ck_activities_attempts_score CHECK (score IS NULL OR (score >= 0 AND score <= 100)),
                                     CONSTRAINT ck_activities_attempts_correct_count CHECK (correct_count >= 0),
                                     CONSTRAINT ck_activities_attempts_total_count CHECK (total_count >= 0),
                                     CONSTRAINT ck_activities_attempts_correct_vs_total CHECK (correct_count <= total_count),
                                     CONSTRAINT ck_activities_attempts_dates CHECK (completed_at IS NULL OR completed_at >= started_at)
);

CREATE TABLE evaluation_attempts (
                                     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                     evaluation_id UUID NOT NULL,
                                     student_id UUID NOT NULL,
                                     attempt_number INTEGER NOT NULL DEFAULT 1,
                                     answers JSONB NOT NULL DEFAULT '{}'::jsonb,
                                     question_snapshot JSONB NOT NULL DEFAULT '[]'::jsonb,
                                     score NUMERIC(5,2),
                                     correct_count INTEGER NOT NULL DEFAULT 0,
                                     total_count INTEGER NOT NULL DEFAULT 0,
                                     estado_entrega VARCHAR(50) NOT NULL,
                                     time_spent_seconds INTEGER,
                                     started_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     deadline_at TIMESTAMPTZ,
                                     completed_at TIMESTAMPTZ,

                                     CONSTRAINT fk_attempts_evaluation
                                         FOREIGN KEY (evaluation_id) REFERENCES evaluations(id)
                                             ON UPDATE CASCADE ON DELETE CASCADE,
                                     CONSTRAINT fk_attempts_student
                                         FOREIGN KEY (student_id) REFERENCES users(id)
                                             ON UPDATE CASCADE ON DELETE CASCADE,
                                     CONSTRAINT uq_web_evaluation_attempt UNIQUE (evaluation_id, student_id, attempt_number),
                                     CONSTRAINT ck_attempts_attempt_number CHECK (attempt_number > 0),
                                     CONSTRAINT ck_attempts_score CHECK (score IS NULL OR (score >= 0 AND score <= 100)),
                                     CONSTRAINT ck_attempts_correct_count CHECK (correct_count >= 0),
                                     CONSTRAINT ck_attempts_total_count CHECK (total_count >= 0),
                                     CONSTRAINT ck_attempts_correct_vs_total CHECK (correct_count <= total_count),
                                     CONSTRAINT ck_attempts_dates CHECK (completed_at IS NULL OR completed_at >= started_at),
                                     CONSTRAINT ck_attempts_time_spent CHECK (time_spent_seconds IS NULL OR time_spent_seconds >= 0)
);

CREATE TABLE evaluation_attempt_answers (
                                            attempt_id UUID NOT NULL,
                                            question_id UUID NOT NULL,
                                            selected_option_id UUID,
                                            is_correct BOOLEAN NOT NULL DEFAULT FALSE,
                                            points_earned NUMERIC(6,2) NOT NULL DEFAULT 0.00,
                                            answered_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                            CONSTRAINT pk_eval_attempt_answers PRIMARY KEY (attempt_id, question_id),
                                            CONSTRAINT fk_eval_attempt_answers_attempt
                                                FOREIGN KEY (attempt_id) REFERENCES evaluation_attempts(id)
                                                    ON UPDATE CASCADE ON DELETE CASCADE,
                                            CONSTRAINT fk_eval_attempt_answers_question
                                                FOREIGN KEY (question_id) REFERENCES evaluation_questions(id)
                                                    ON UPDATE CASCADE ON DELETE CASCADE,
                                            CONSTRAINT fk_eval_attempt_answers_option
                                                FOREIGN KEY (selected_option_id) REFERENCES evaluation_question_options(id)
                                                    ON UPDATE CASCADE ON DELETE SET NULL,
                                            CONSTRAINT ck_eval_attempt_answers_points CHECK (points_earned >= 0)
);

-- ============================================================
-- 3. ÍNDICES
-- ============================================================

CREATE UNIQUE INDEX idx_web_users_email_normalized
    ON users (LOWER(email));

CREATE INDEX idx_web_eval_questions
    ON evaluation_questions (evaluation_id);

CREATE INDEX idx_web_eval_options
    ON evaluation_question_options (question_id);

CREATE INDEX idx_web_eval_answers
    ON evaluation_attempt_answers (attempt_id);

CREATE UNIQUE INDEX uq_web_pending_eval
    ON evaluation_attempts (evaluation_id, student_id)
    WHERE estado_entrega = 'pending';

CREATE UNIQUE INDEX uq_web_pending_activity
    ON activities_attempts (activity_id, student_id)
    WHERE estado_entrega = 'pending';

-- ============================================================
-- 4. VISTAS
-- ============================================================

CREATE OR REPLACE VIEW student_module_access AS
SELECT
    ma.id,
    ma.module_id,
    cm.course_id,
    c.academic_period_id,
    ap.is_visible AS period_visible,
    ma.student_id,
    cm.title AS module_title,
    ma.enabled,
    (
        ma.enabled
            AND (ma.expires_at IS NULL OR ma.expires_at > CURRENT_TIMESTAMP)
            AND (ma.disabled_at IS NULL OR ma.disabled_at > CURRENT_TIMESTAMP)
        ) AS currently_enabled,
    ma.enabled_at,
    ma.disabled_at,
    ma.expires_at
FROM module_access ma
         JOIN course_modules cm ON cm.id = ma.module_id
         JOIN courses c ON c.id = cm.course_id
         JOIN academic_periods ap ON ap.id = c.academic_period_id;

CREATE OR REPLACE VIEW student_practice_access AS
SELECT
    pa.id,
    pa.practice_id,
    p.module_id,
    cm.course_id,
    c.academic_period_id,
    ap.is_visible AS period_visible,
    pa.student_id,
    p.title AS practice_title,
    pa.enabled,
    (
        pa.enabled
            AND (pa.expires_at IS NULL OR pa.expires_at > CURRENT_TIMESTAMP)
            AND (pa.disabled_at IS NULL OR pa.disabled_at > CURRENT_TIMESTAMP)
        ) AS currently_enabled,
    pa.enabled_at,
    pa.disabled_at,
    pa.expires_at
FROM practice_access pa
         JOIN practices p ON p.id = pa.practice_id
         JOIN course_modules cm ON cm.id = p.module_id
         JOIN courses c ON c.id = cm.course_id
         JOIN academic_periods ap ON ap.id = c.academic_period_id;