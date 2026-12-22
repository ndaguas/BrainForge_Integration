-- ============================================================
-- 3. TRIGGERS
-- ============================================================

CREATE TRIGGER trg_institutions_updated_at
    BEFORE UPDATE ON institutions
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_departments_updated_at
    BEFORE UPDATE ON departments
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_academic_periods_updated_at
    BEFORE UPDATE ON academic_periods
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_user_preferences_updated_at
    BEFORE UPDATE ON user_preferences
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_app_settings_updated_at
    BEFORE UPDATE ON app_settings
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_ai_models_updated_at
    BEFORE UPDATE ON ai_models
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_courses_updated_at
    BEFORE UPDATE ON courses
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_modules_updated_at
    BEFORE UPDATE ON course_modules
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_activities_updated_at
    BEFORE UPDATE ON activities
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_practices_updated_at
    BEFORE UPDATE ON practices
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_evaluations_updated_at
    BEFORE UPDATE ON evaluations
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();



CREATE TRIGGER trg_module_access_updated_at
    BEFORE UPDATE ON module_access
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_practice_access_updated_at
    BEFORE UPDATE ON practice_access
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_progress_updated_at
    BEFORE UPDATE ON user_progress
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_activities_attempts_updated_at
    BEFORE UPDATE ON activities_attempts
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_otps_updated_at
    BEFORE UPDATE ON otps
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_evaluation_questions_updated_at BEFORE UPDATE ON evaluation_questions FOR EACH ROW EXECUTE FUNCTION set_updated_at();


CREATE OR REPLACE FUNCTION brainforge_notify_catalog_change() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN
 PERFORM pg_notify('brainforge_catalog_changed',''); RETURN NULL; END; $$;
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON courses FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON course_modules FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON course_students FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON activities FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON evaluations FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON evaluation_questions FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON evaluation_question_options FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON evaluation_attempts FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON activities_attempts FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON module_access FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();
CREATE TRIGGER bf_catalog_change AFTER INSERT OR UPDATE OR DELETE ON users FOR EACH STATEMENT EXECUTE FUNCTION brainforge_notify_catalog_change();