-- CHIFAA PostgreSQL schema
-- Run this script in pgAdmin Query Tool after creating and connecting to chifaa_db.
-- PostgreSQL 13+ recommended. This creates the 21 tables from the project specification.
-- It does NOT insert real patient data.

BEGIN;

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1. Pseudonymous user profile
CREATE TABLE users (
    user_pid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    age_band VARCHAR(10) NOT NULL CHECK (age_band IN ('18-29','30-39','40-49','50-59','60+')),
    governorate CHAR(5) NOT NULL,
    preferred_language VARCHAR(10) NOT NULL CHECK (preferred_language IN ('Darija','French','MSA','Mixed')),
    access_channel VARCHAR(10) CHECK (access_channel IN ('App','Web','WhatsApp','Voice')),
    age_confirmed_18plus BOOLEAN NOT NULL CHECK (age_confirmed_18plus = TRUE),
    registration_date DATE NOT NULL DEFAULT CURRENT_DATE,
    last_active_date DATE CHECK (last_active_date IS NULL OR last_active_date >= registration_date)
);

-- 2. Direct identifiers: encrypted values only
CREATE TABLE identities (
    identity_record_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_pid UUID NOT NULL UNIQUE REFERENCES users(user_pid) ON DELETE CASCADE,
    phone_number_enc BYTEA NOT NULL,
    phone_hash CHAR(64) NOT NULL UNIQUE,
    display_name_enc BYTEA,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 3. Consent history
CREATE TABLE consents (
    consent_id VARCHAR(8) PRIMARY KEY CHECK (consent_id ~ '^CS-[0-9]{5}$'),
    user_pid UUID REFERENCES users(user_pid) ON DELETE SET NULL,
    consent_purpose VARCHAR(25) NOT NULL CHECK (consent_purpose IN
        ('Service use','Health data','AI training reuse','Research interview','Survey','Usability test','Recording')),
    consent_version VARCHAR(10) NOT NULL CHECK (consent_version ~ '^v[0-9]+[.][0-9]+$'),
    consent_status VARCHAR(10) NOT NULL CHECK (consent_status IN ('Given','Withdrawn','Expired')),
    given_at TIMESTAMPTZ NOT NULL,
    withdrawn_at TIMESTAMPTZ,
    capture_method VARCHAR(20) NOT NULL CHECK (capture_method IN ('In-app','Written form','Recorded verbal')),
    CHECK (withdrawn_at IS NULL OR withdrawn_at >= given_at),
    CHECK ((consent_status = 'Withdrawn' AND withdrawn_at IS NOT NULL)
        OR (consent_status <> 'Withdrawn'))
);

-- 4. Staff accounts (created before tables that reference staff)
CREATE TABLE staff (
    staff_id VARCHAR(10) PRIMARY KEY,
    login VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN
        ('Data steward','Clinical reviewer','Safety reviewer','Content team','Admin')),
    mfa_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    mfa_secret_enc BYTEA,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 5. Health profile
CREATE TABLE health_profiles (
    user_pid UUID PRIMARY KEY REFERENCES users(user_pid) ON DELETE CASCADE,
    cancer_type VARCHAR(25) CHECK (cancer_type IN ('Breast','Cervical','Other','Prefer not to say')),
    care_phase VARCHAR(30),
    diagnosis_period_band VARCHAR(10) CHECK (diagnosis_period_band IN ('<1 yr','1-2 yrs','3-5 yrs','>5 yrs')),
    diagnosis_year SMALLINT CHECK (diagnosis_year BETWEEN 1950 AND EXTRACT(YEAR FROM CURRENT_DATE)::INT),
    facility_type VARCHAR(20) CHECK (facility_type IN ('Public hospital','Private clinic','Abroad','Prefer not to say')),
    fertility_info_interest BOOLEAN,
    health_consent_version VARCHAR(10) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 6. Multiple treatments for one health profile
CREATE TABLE health_profile_treatments (
    user_pid UUID NOT NULL REFERENCES health_profiles(user_pid) ON DELETE CASCADE,
    treatment_type VARCHAR(20) NOT NULL CHECK (treatment_type IN
        ('Surgery','Reconstruction','Chemotherapy','Radiotherapy','Hormone therapy',
         'Targeted therapy','Immunotherapy','Prefer not to say')),
    PRIMARY KEY (user_pid, treatment_type)
);

-- 7. Dated health check-ins
CREATE TABLE health_checkins (
    checkin_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_pid UUID NOT NULL REFERENCES users(user_pid) ON DELETE CASCADE,
    checkin_date DATE NOT NULL,
    CONSTRAINT uq_health_checkins_user_date UNIQUE (user_pid, checkin_date)
);

-- 8. Multiple side effects for one check-in
CREATE TABLE checkin_side_effects (
    checkin_id UUID NOT NULL REFERENCES health_checkins(checkin_id) ON DELETE CASCADE,
    side_effect VARCHAR(25) NOT NULL,
    PRIMARY KEY (checkin_id, side_effect)
);

-- 9. Chat sessions
CREATE TABLE chat_sessions (
    session_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_pid UUID NOT NULL REFERENCES users(user_pid) ON DELETE CASCADE,
    channel VARCHAR(10) NOT NULL CHECK (channel IN ('App','Web','WhatsApp','Voice')),
    started_at TIMESTAMPTZ NOT NULL,
    ended_at TIMESTAMPTZ CHECK (ended_at IS NULL OR ended_at >= started_at)
);

-- 10. Medical knowledge entries (staff reviewer FK)
CREATE TABLE kb_items (
    content_id VARCHAR(7) PRIMARY KEY CHECK (content_id ~ '^KB-[0-9]{4}$'),
    clinical_reviewer VARCHAR(10) REFERENCES staff(staff_id) ON DELETE RESTRICT,
    superseded_by VARCHAR(7) REFERENCES kb_items(content_id) ON DELETE SET NULL,
    title VARCHAR(200) NOT NULL,
    topic VARCHAR(50) NOT NULL,
    content_text TEXT NOT NULL,
    language VARCHAR(10) NOT NULL CHECK (language IN ('Darija','French','MSA')),
    source_type VARCHAR(25) NOT NULL,
    source_reference TEXT NOT NULL,
    evidence_level VARCHAR(20) CHECK (evidence_level IN ('High','Moderate','Low','Expert opinion')),
    local_applicability VARCHAR(20) CHECK (local_applicability IN ('Applies','Needs adaptation','Not applicable')),
    content_version VARCHAR(10) NOT NULL CHECK (content_version ~ '^v[0-9]+[.][0-9]+$'),
    approval_status VARCHAR(20) NOT NULL DEFAULT 'Draft'
        CHECK (approval_status IN ('Draft','Clinically approved','Retired')),
    review_date DATE,
    expiry_date DATE,
    is_fictional BOOLEAN NOT NULL DEFAULT TRUE,
    CHECK (approval_status <> 'Clinically approved'
        OR (clinical_reviewer IS NOT NULL AND review_date IS NOT NULL)),
    CHECK (expiry_date IS NULL OR review_date IS NULL OR expiry_date > review_date)
);

-- 11. Service directory
CREATE TABLE organisations (
    org_id VARCHAR(7) PRIMARY KEY CHECK (org_id ~ '^ORG-[0-9]{3}$'),
    org_name VARCHAR(200) NOT NULL,
    service_type VARCHAR(30) NOT NULL,
    governorate CHAR(5) NOT NULL,
    contact_phone VARCHAR(20),
    address TEXT,
    cost VARCHAR(20) CHECK (cost IN ('Free','Covered by CNAM','Paid','Unknown')),
    verified_date DATE NOT NULL,
    verification_method VARCHAR(25) CHECK (verification_method IN
        ('Phone call','Site visit','Partner confirmation'))
);

-- 12. Languages offered by each organisation
CREATE TABLE organisation_languages (
    org_id VARCHAR(7) NOT NULL REFERENCES organisations(org_id) ON DELETE CASCADE,
    language VARCHAR(10) NOT NULL CHECK (language IN ('Darija','French','MSA')),
    PRIMARY KEY (org_id, language)
);

-- 13. Safety events
CREATE TABLE safety_events (
    event_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_pid UUID REFERENCES users(user_pid) ON DELETE SET NULL,
    session_id UUID REFERENCES chat_sessions(session_id) ON DELETE SET NULL,
    reviewer_id VARCHAR(10) REFERENCES staff(staff_id) ON DELETE RESTRICT,
    org_id VARCHAR(7) REFERENCES organisations(org_id) ON DELETE SET NULL,
    trigger_type VARCHAR(30) NOT NULL,
    severity VARCHAR(10) NOT NULL CHECK (severity IN ('Low','Medium','High','Critical')),
    action_taken VARCHAR(20) CHECK (action_taken IN ('Resource shared','Human contacted','Referral','None needed')),
    event_status VARCHAR(12) NOT NULL DEFAULT 'Open'
        CHECK (event_status IN ('Open','In progress','Resolved','Closed')),
    flagged_at TIMESTAMPTZ NOT NULL,
    resolved_at TIMESTAMPTZ CHECK (resolved_at IS NULL OR resolved_at >= flagged_at),
    referral_outcome VARCHAR(10) CHECK (referral_outcome IN ('Contacted','Attended','Declined','Unknown','N/A'))
);

-- 14. Messages
CREATE TABLE messages (
    message_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES chat_sessions(session_id) ON DELETE CASCADE,
    content_id VARCHAR(7) REFERENCES kb_items(content_id) ON DELETE SET NULL,
    sender_role VARCHAR(15) NOT NULL CHECK (sender_role IN ('User','AI','Human reviewer')),
    message_timestamp TIMESTAMPTZ NOT NULL,
    message_text TEXT NOT NULL,
    detected_language VARCHAR(10) CHECK (detected_language IN ('Darija','French','MSA','Mixed')),
    topic_tag VARCHAR(50),
    distress_flag BOOLEAN NOT NULL DEFAULT FALSE,
    rephrase_flag BOOLEAN NOT NULL DEFAULT FALSE,
    error_flag BOOLEAN NOT NULL DEFAULT FALSE,
    response_latency_ms INTEGER CHECK (response_latency_ms IS NULL OR response_latency_ms >= 0),
    kb_version VARCHAR(12) CHECK (kb_version IS NULL OR kb_version ~ '^KB-[0-9]{8}$'),
    user_feedback SMALLINT CHECK (user_feedback BETWEEN 1 AND 5)
);

-- 15. Educational game modules
CREATE TABLE game_modules (
    module_id VARCHAR(5) PRIMARY KEY CHECK (module_id ~ '^GM-[0-9]{2}$'),
    title VARCHAR(200) NOT NULL,
    topic VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 16. Game attempts
CREATE TABLE game_attempts (
    attempt_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_pid UUID NOT NULL REFERENCES users(user_pid) ON DELETE CASCADE,
    module_id VARCHAR(5) NOT NULL REFERENCES game_modules(module_id) ON DELETE RESTRICT,
    attempt_number SMALLINT NOT NULL CHECK (attempt_number >= 1),
    pre_score SMALLINT CHECK (pre_score BETWEEN 0 AND 100),
    quiz_score SMALLINT CHECK (quiz_score BETWEEN 0 AND 100),
    completion_status VARCHAR(10) NOT NULL CHECK (completion_status IN ('Started','Completed')),
    completed_at TIMESTAMPTZ,
    UNIQUE (user_pid, module_id, attempt_number),
    CHECK (completion_status <> 'Completed' OR completed_at IS NOT NULL)
);

-- 17. Survey responses
CREATE TABLE survey_responses (
    response_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_pid UUID NOT NULL REFERENCES users(user_pid) ON DELETE CASCADE,
    consent_id VARCHAR(8) NOT NULL REFERENCES consents(consent_id) ON DELETE RESTRICT,
    survey_wave VARCHAR(5) NOT NULL CHECK (survey_wave ~ '^W[0-9]+$'),
    survey_date DATE NOT NULL,
    time_since_diagnosis_band VARCHAR(10) CHECK (time_since_diagnosis_band IN ('<1 yr','1-2 yrs','3-5 yrs','>5 yrs')),
    quality_of_life_score NUMERIC(5,2),
    chifaa_satisfaction SMALLINT CHECK (chifaa_satisfaction BETWEEN 1 AND 5),
    open_comments TEXT
);

-- 18. Survey unmet-needs association
CREATE TABLE survey_unmet_needs (
    response_id UUID NOT NULL REFERENCES survey_responses(response_id) ON DELETE CASCADE,
    need VARCHAR(15) NOT NULL CHECK (need IN
        ('Information','Emotional','Financial','Legal','Fertility','Practical','Other')),
    PRIMARY KEY (response_id, need)
);

-- 19. Survey support-sources association
CREATE TABLE survey_support_sources (
    response_id UUID NOT NULL REFERENCES survey_responses(response_id) ON DELETE CASCADE,
    source VARCHAR(15) NOT NULL CHECK (source IN
        ('Family','Peers','Association','Clinician','Online','CHIFAA')),
    PRIMARY KEY (response_id, source)
);

-- 20. Data requests
CREATE TABLE data_requests (
    request_id VARCHAR(7) PRIMARY KEY CHECK (request_id ~ '^REQ-[0-9]{3}$'),
    user_pid UUID REFERENCES users(user_pid) ON DELETE SET NULL,
    handled_by VARCHAR(10) REFERENCES staff(staff_id) ON DELETE RESTRICT,
    record_type VARCHAR(25) NOT NULL CHECK (record_type IN
        ('Access request','Rectification','Deletion request','Consent withdrawal','Incident / breach')),
    received_at DATE NOT NULL,
    closed_at DATE CHECK (closed_at IS NULL OR closed_at >= received_at),
    outcome TEXT,
    inpdp_notified BOOLEAN NOT NULL DEFAULT FALSE
);

-- 21. Staff access audit log
CREATE TABLE access_log (
    log_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    staff_id VARCHAR(10) NOT NULL REFERENCES staff(staff_id) ON DELETE RESTRICT,
    table_name VARCHAR(50) NOT NULL,
    record_ref VARCHAR(50) NOT NULL,
    action VARCHAR(10) NOT NULL CHECK (action IN ('Read','Export','Edit','Delete')),
    accessed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    purpose VARCHAR(20) NOT NULL CHECK (purpose IN
        ('Safety follow-up','Support','Analysis','Maintenance','Audit','Other'))
);

CREATE OR REPLACE FUNCTION prevent_access_log_mutation()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    RAISE EXCEPTION 'access_log is append-only';
END;
$$;

CREATE TRIGGER access_log_append_only
BEFORE UPDATE OR DELETE ON access_log
FOR EACH ROW EXECUTE FUNCTION prevent_access_log_mutation();

-- Helpful indexes for common lookups and joins
CREATE INDEX idx_consents_user_purpose_status ON consents(user_pid, consent_purpose, consent_status);
CREATE INDEX idx_health_checkins_user_date ON health_checkins(user_pid, checkin_date DESC);
CREATE INDEX idx_chat_sessions_user_started ON chat_sessions(user_pid, started_at DESC);
CREATE INDEX idx_messages_session_timestamp ON messages(session_id, message_timestamp);
CREATE INDEX idx_safety_events_status_severity ON safety_events(event_status, severity);
CREATE INDEX idx_kb_items_topic_language_status ON kb_items(topic, language, approval_status);
CREATE INDEX idx_organisations_governorate_type ON organisations(governorate, service_type);
CREATE INDEX idx_data_requests_user_received ON data_requests(user_pid, received_at DESC);
CREATE INDEX idx_access_log_staff_time ON access_log(staff_id, accessed_at DESC);

COMMIT;

-- IMPORTANT IMPLEMENTATION NOTES:
-- 1) The specification refers to catalogue codes AT-007, AT-022, AT-032, AT-044 and AT-073
--    but the detailed table pages do not enumerate their allowed values. Those CHECK constraints
--    are intentionally left for the finalized catalogue rather than inventing values.
-- 2) Enforce the active "Health data" consent requirement in the Spring service/security layer
--    before reading or writing health_profiles and health_checkins. A CHECK constraint cannot
--    safely enforce this cross-table authorization rule.
-- 3) The identities encryption columns are BYTEA. Encrypt/decrypt phone/name in the application;
--    never store plaintext values there. phone_hash should be a keyed HMAC, not a plain hash.
-- 4) Only synthetic/fictitious data should be used for project demonstrations.
