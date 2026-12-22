-- ============================================================
-- BrainForge - System Logs y Notificaciones de Actividades (V5)
-- ============================================================

CREATE TABLE system_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    level VARCHAR(20) NOT NULL DEFAULT 'INFO',
    category VARCHAR(60) NOT NULL DEFAULT 'system',
    action VARCHAR(120) NOT NULL,
    actor_user_id UUID,
    resource_type VARCHAR(80),
    resource_id VARCHAR(120),
    message TEXT NOT NULL,
    details JSONB NOT NULL DEFAULT '{}'::jsonb,
    ip_address VARCHAR(64),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_system_logs_actor
        FOREIGN KEY (actor_user_id) REFERENCES users(id)
            ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_system_logs_level
        CHECK (level IN ('DEBUG', 'INFO', 'WARN', 'ERROR')),
    CONSTRAINT ck_system_logs_details_object
        CHECK (jsonb_typeof(details) = 'object')
);

CREATE INDEX idx_system_logs_created_at ON system_logs(created_at DESC);
CREATE INDEX idx_system_logs_level ON system_logs(level);
CREATE INDEX idx_system_logs_category ON system_logs(category);
CREATE INDEX idx_system_logs_actor ON system_logs(actor_user_id);

-- Ampliar tipos permitidos de notificaciones para soportar filtros por actividades
ALTER TABLE notifications DROP CONSTRAINT IF EXISTS ck_notifications_type;
ALTER TABLE notifications
    ADD CONSTRAINT ck_notifications_type
        CHECK (type IN ('course', 'activity', 'evaluation', 'module_access', 'system'));
