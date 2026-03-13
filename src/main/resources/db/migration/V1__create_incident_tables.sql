-- V1__create_incident_tables.sql
-- ITSM Incident Service — Initial Schema
-- Azure SQL (MS SQL Server compatible)

-- ── Incidents Table ──────────────────────────────────────────────────────────
CREATE TABLE incidents (
    incident_id         NVARCHAR(36)   NOT NULL,
    tenant_id           NVARCHAR(100)  NOT NULL,
    title               NVARCHAR(500)  NOT NULL,
    description         NVARCHAR(MAX)  NOT NULL,
    status              NVARCHAR(20)   NOT NULL  DEFAULT 'NEW',
    priority            NVARCHAR(5)    NOT NULL,
    category            NVARCHAR(30)   NOT NULL,
    reported_by         NVARCHAR(100)  NOT NULL,
    assigned_to         NVARCHAR(100)  NULL,
    assigned_group      NVARCHAR(100)  NULL,
    affected_ci_id      NVARCHAR(100)  NULL,
    sla_id              NVARCHAR(100)  NULL,
    created_at          DATETIME2      NOT NULL  DEFAULT SYSUTCDATETIME(),
    updated_at          DATETIME2      NOT NULL  DEFAULT SYSUTCDATETIME(),
    resolved_at         DATETIME2      NULL,
    closed_at           DATETIME2      NULL,
    sla_breach_at       DATETIME2      NULL,
    resolution_note     NVARCHAR(MAX)  NULL,
    reopen_count        INT            NOT NULL  DEFAULT 0,
    version             BIGINT         NOT NULL  DEFAULT 0,

    CONSTRAINT PK_incidents PRIMARY KEY (incident_id)
);

-- ── Indexes ───────────────────────────────────────────────────────────────────
CREATE INDEX idx_incidents_tenant_id   ON incidents (tenant_id);
CREATE INDEX idx_incidents_status      ON incidents (status);
CREATE INDEX idx_incidents_assigned_to ON incidents (assigned_to);
CREATE INDEX idx_incidents_sla_breach  ON incidents (sla_breach_at)
    WHERE sla_breach_at IS NOT NULL;
CREATE INDEX idx_incidents_created_at  ON incidents (created_at DESC);

-- Composite index for common queries: tenant + status listing
CREATE INDEX idx_incidents_tenant_status ON incidents (tenant_id, status, created_at DESC);

-- ── Outbox Table (Transactional Outbox Pattern) ───────────────────────────────
CREATE TABLE incident_outbox (
    id              BIGINT IDENTITY(1,1) NOT NULL,
    incident_id     NVARCHAR(36)   NOT NULL,
    tenant_id       NVARCHAR(100)  NOT NULL,
    event_type      NVARCHAR(100)  NOT NULL,
    kafka_topic     NVARCHAR(200)  NOT NULL,
    payload         NVARCHAR(MAX)  NOT NULL,
    processed       BIT            NOT NULL  DEFAULT 0,
    created_at      DATETIME2      NOT NULL  DEFAULT SYSUTCDATETIME(),
    processed_at    DATETIME2      NULL,
    retry_count     INT            NOT NULL  DEFAULT 0,

    CONSTRAINT PK_incident_outbox PRIMARY KEY (id)
);

CREATE INDEX idx_outbox_processed  ON incident_outbox (processed, created_at);
CREATE INDEX idx_outbox_tenant     ON incident_outbox (tenant_id);

-- ── Comments / Notes Table ─────────────────────────────────────────────────
CREATE TABLE incident_notes (
    note_id         NVARCHAR(36)   NOT NULL,
    incident_id     NVARCHAR(36)   NOT NULL,
    tenant_id       NVARCHAR(100)  NOT NULL,
    note_text       NVARCHAR(MAX)  NOT NULL,
    created_by      NVARCHAR(100)  NOT NULL,
    created_at      DATETIME2      NOT NULL  DEFAULT SYSUTCDATETIME(),
    is_internal     BIT            NOT NULL  DEFAULT 0,   -- internal agent note vs customer-visible

    CONSTRAINT PK_incident_notes     PRIMARY KEY (note_id),
    CONSTRAINT FK_notes_incident      FOREIGN KEY (incident_id) REFERENCES incidents(incident_id)
);

CREATE INDEX idx_notes_incident ON incident_notes (incident_id, created_at DESC);

-- ── Audit Log Table ───────────────────────────────────────────────────────────
CREATE TABLE incident_audit_log (
    log_id          BIGINT IDENTITY(1,1) NOT NULL,
    incident_id     NVARCHAR(36)   NOT NULL,
    tenant_id       NVARCHAR(100)  NOT NULL,
    action          NVARCHAR(100)  NOT NULL,   -- e.g. CREATED, ASSIGNED, RESOLVED
    performed_by    NVARCHAR(100)  NOT NULL,
    old_value       NVARCHAR(MAX)  NULL,
    new_value       NVARCHAR(MAX)  NULL,
    timestamp       DATETIME2      NOT NULL  DEFAULT SYSUTCDATETIME(),

    CONSTRAINT PK_incident_audit PRIMARY KEY (log_id)
);

CREATE INDEX idx_audit_incident ON incident_audit_log (incident_id, timestamp DESC);
CREATE INDEX idx_audit_tenant   ON incident_audit_log (tenant_id, timestamp DESC);
