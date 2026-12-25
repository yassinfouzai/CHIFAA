-- CHIFAA synthetic demonstration dataset.
-- Apply database\chifaa_schema.sql before this script.

BEGIN;

SET LOCAL TIME ZONE 'UTC';
INSERT INTO users (
    user_pid,
    age_band,
    governorate,
    preferred_language,
    access_channel,
    age_confirmed_18plus,
    registration_date,
    last_active_date
)
SELECT
    md5('chifaa-demo-user-' || n)::uuid,
    (ARRAY['18-29', '30-39', '40-49', '50-59', '60+'])
        [((n - 1) % 5) + 1],
    (ARRAY[
        'TN-11', 'TN-12', 'TN-13', 'TN-14', 'TN-21', 'TN-22',
        'TN-23', 'TN-31', 'TN-32', 'TN-33', 'TN-34', 'TN-41',
        'TN-42', 'TN-43', 'TN-51', 'TN-52', 'TN-53', 'TN-61',
        'TN-71', 'TN-72', 'TN-73', 'TN-81', 'TN-82', 'TN-83'
    ])[((n - 1) % 24) + 1],
    (ARRAY['Darija', 'French', 'MSA', 'Mixed']) [((n - 1) % 4) + 1],
    (ARRAY['App', 'Web', 'WhatsApp', 'Voice']) [((n - 1) % 4) + 1],
    TRUE,
    DATE '2024-01-01' + ((n - 1) % 365),
    DATE '2025-01-01' + ((n - 1) % 90)
FROM generate_series(1, 200) AS n
ON CONFLICT (user_pid) DO NOTHING;

INSERT INTO consents (
    consent_id, user_pid, consent_purpose, consent_version,
    consent_status, given_at, capture_method
)
SELECT
    'CS-' || lpad((60000 + n)::text, 5, '0'),
    md5('chifaa-demo-user-' || n)::uuid,
    'Service use',
    'v1.0',
    'Given',
    TIMESTAMPTZ '2025-01-01 12:00:00+00' + (n * INTERVAL '1 minute'),
    'In-app'
FROM generate_series(1, 200) AS n
ON CONFLICT (consent_id) DO NOTHING;

INSERT INTO consents (
    consent_id, user_pid, consent_purpose, consent_version,
    consent_status, given_at, capture_method
)
SELECT
    'CS-' || lpad((60200 + n)::text, 5, '0'),
    md5('chifaa-demo-user-' || n)::uuid,
    'Health data',
    'v1.0',
    'Given',
    TIMESTAMPTZ '2025-01-02 12:00:00+00' + (n * INTERVAL '1 minute'),
    'In-app'
FROM generate_series(1, 200) AS n
ON CONFLICT (consent_id) DO NOTHING;

INSERT INTO consents (
    consent_id, user_pid, consent_purpose, consent_version,
    consent_status, given_at, capture_method
)
SELECT
    'CS-' || lpad((60400 + n)::text, 5, '0'),
    md5('chifaa-demo-user-' || n)::uuid,
    'Survey',
    'v1.0',
    'Given',
    TIMESTAMPTZ '2025-01-03 12:00:00+00' + (n * INTERVAL '1 minute'),
    'In-app'
FROM generate_series(1, 200) AS n
ON CONFLICT (consent_id) DO NOTHING;

-- Synthetic health profiles use only values permitted by the schema.
INSERT INTO health_profiles (
    user_pid,
    cancer_type,
    diagnosis_period_band,
    diagnosis_year,
    facility_type,
    fertility_info_interest,
    health_consent_version
)
SELECT
    md5('chifaa-demo-user-' || n)::uuid,
    CASE WHEN n % 4 = 0 THEN 'Prefer not to say' ELSE 'Breast' END,
    (ARRAY['<1 yr', '1-2 yrs', '3-5 yrs', '>5 yrs'])
        [((n - 1) % 4) + 1],
    (2018 + ((n - 1) % 8))::smallint,
    (ARRAY[
        'Public hospital', 'Private clinic', 'Abroad', 'Prefer not to say'
    ])[((n - 1) % 4) + 1],
    (n % 2 = 0),
    'v1.0'
FROM generate_series(1, 200) AS n
ON CONFLICT (user_pid) DO NOTHING;

INSERT INTO health_profile_treatments (user_pid, treatment_type)
SELECT
    md5('chifaa-demo-user-' || n)::uuid,
    (ARRAY[
        'Surgery', 'Chemotherapy', 'Radiotherapy', 'Hormone therapy',
        'Targeted therapy', 'Immunotherapy', 'Reconstruction',
        'Prefer not to say'
    ])[((n - 1) % 8) + 1]
FROM generate_series(1, 200) AS n
ON CONFLICT (user_pid, treatment_type) DO NOTHING;

-- One synthetic dated check-in per user. No real clinical effects are seeded.
INSERT INTO health_checkins (checkin_id, user_pid, checkin_date)
SELECT
    md5('chifaa-demo-checkin-' || n)::uuid,
    md5('chifaa-demo-user-' || n)::uuid,
    DATE '2025-02-01' + ((n - 1) % 28)
FROM generate_series(1, 200) AS n
ON CONFLICT (checkin_id) DO NOTHING;

-- 50 explicitly fictional, unapproved content placeholders.
INSERT INTO kb_items (
    content_id, title, topic, content_text, language,
    source_type, source_reference, content_version,
    approval_status, is_fictional
)
SELECT
    'KB-' || lpad(n::text, 4, '0'),
    'Fictional demo card ' || lpad(n::text, 3, '0'),
    'Demo placeholder',
    'Fictional demonstration content only. This is not medical information, '
        || 'has not been reviewed by a clinician, and must not be used to '
        || 'guide care.',
    (ARRAY['French', 'Darija', 'MSA']) [((n - 1) % 3) + 1],
    'Fictional demo',
    'Synthetic placeholder; no external source.',
    'v1.0',
    'Draft',
    TRUE
FROM generate_series(1, 50) AS n
ON CONFLICT (content_id) DO NOTHING;

-- 30 unmistakably synthetic directory entries. Contact numbers are omitted.
INSERT INTO organisations (
    org_id, org_name, service_type, governorate,
    contact_phone, address, cost, verified_date, verification_method
)
SELECT
    'ORG-' || lpad(n::text, 3, '0'),
    'SYNTHETIC DEMO ONLY - Service ' || lpad(n::text, 3, '0'),
    (ARRAY[
        'Oncology', 'Psychological', 'Legal', 'Fertility', 'Financial',
        'Peer support', 'Prostheses and wigs', 'Transport',
        'CNAM assistance'
    ])[((n - 1) % 9) + 1],
    (ARRAY[
        'TN-11', 'TN-12', 'TN-13', 'TN-14', 'TN-21', 'TN-22',
        'TN-23', 'TN-31', 'TN-32', 'TN-33', 'TN-34', 'TN-41',
        'TN-42', 'TN-43', 'TN-51', 'TN-52', 'TN-53', 'TN-61',
        'TN-71', 'TN-72', 'TN-73', 'TN-81', 'TN-82', 'TN-83'
    ])[((n - 1) % 24) + 1],
    NULL,
    'Fictional test record - do not contact.',
    'Unknown',
    DATE '2024-01-01' + (n - 1),
    NULL
FROM generate_series(1, 30) AS n
ON CONFLICT (org_id) DO NOTHING;

INSERT INTO organisation_languages (org_id, language)
SELECT
    'ORG-' || lpad(n::text, 3, '0'),
    (ARRAY['French', 'Darija', 'MSA']) [((n - 1) % 3) + 1]
FROM generate_series(1, 30) AS n
ON CONFLICT (org_id, language) DO NOTHING;

-- 100 closed synthetic conversations, five messages each (500 total).
INSERT INTO chat_sessions (session_id, user_pid, channel, started_at, ended_at)
SELECT
    md5('chifaa-demo-session-' || n)::uuid,
    md5('chifaa-demo-user-' || n)::uuid,
    'App',
    TIMESTAMPTZ '2025-03-01 09:00:00+00'
        + ((n - 1) * INTERVAL '1 hour'),
    TIMESTAMPTZ '2025-03-01 09:10:00+00'
        + ((n - 1) * INTERVAL '1 hour')
FROM generate_series(1, 100) AS n
ON CONFLICT (session_id) DO NOTHING;

INSERT INTO messages (
    message_id, session_id, content_id, sender_role,
    message_timestamp, message_text, detected_language, topic_tag,
    distress_flag, rephrase_flag, error_flag, response_latency_ms,
    kb_version, user_feedback
)
SELECT
    md5('chifaa-demo-message-' || n)::uuid,
    md5('chifaa-demo-session-' || (((n - 1) / 5) + 1))::uuid,
    NULL,
    CASE WHEN (n - 1) % 5 IN (1, 3) THEN 'AI' ELSE 'User' END,
    TIMESTAMPTZ '2025-03-01 09:00:00+00'
        + (((n - 1) / 5) * INTERVAL '1 hour')
        + (((n - 1) % 5) * INTERVAL '1 minute'),
    CASE WHEN (n - 1) % 5 IN (1, 3)
        THEN 'Fictional demo reply. This is not medical advice or a real care recommendation.'
        ELSE 'Fictional demo message ' || lpad(n::text, 4, '0')
            || '. No real user supplied this text.'
    END,
    'French',
    'Demo placeholder',
    FALSE,
    FALSE,
    FALSE,
    CASE WHEN (n - 1) % 5 IN (1, 3) THEN 250 ELSE NULL END,
    NULL,
    CASE WHEN (n - 1) % 5 IN (1, 3)
        THEN ((n - 1) % 5 + 1)::smallint ELSE NULL END
FROM generate_series(1, 500) AS n
ON CONFLICT (message_id) DO NOTHING;

-- Refuse to commit if this dataset is applied to a schema with missing rows.
DO $$
BEGIN
    IF (
        SELECT count(*)
        FROM users
        WHERE user_pid IN (
            SELECT md5('chifaa-demo-user-' || n)::uuid
            FROM generate_series(1, 200) AS n
        )
    ) <> 200 THEN
        RAISE EXCEPTION 'Synthetic demo users were not inserted';
    END IF;

    IF (
        SELECT count(*)
        FROM kb_items
        WHERE content_id BETWEEN 'KB-0001' AND 'KB-0050'
        AND is_fictional
        AND approval_status = 'Draft'
    ) <> 50 THEN
        RAISE EXCEPTION 'Expected 50 fictional draft content cards';
    END IF;

    IF (
        SELECT count(*)
        FROM organisations
        WHERE org_id BETWEEN 'ORG-001' AND 'ORG-030'
        AND org_name LIKE 'SYNTHETIC DEMO ONLY - Service %'
    ) <> 30 THEN
        RAISE EXCEPTION 'Expected 30 synthetic demo organisations';
    END IF;

    IF (
        SELECT count(*)
        FROM messages
        WHERE message_id IN (
            SELECT md5('chifaa-demo-message-' || n)::uuid
            FROM generate_series(1, 500) AS n
        )
    ) <> 500 THEN
        RAISE EXCEPTION 'Expected 500 synthetic demo messages';
    END IF;
END;
$$;

COMMIT;

-- verification :
-- SELECT count(*) FROM users;
-- SELECT count(*) FROM kb_items WHERE is_fictional AND approval_status = 'Draft';
-- SELECT count(*) FROM organisations WHERE org_name LIKE 'SYNTHETIC DEMO ONLY - Service %';
-- SELECT count(*) FROM messages WHERE message_text LIKE 'Fictional demo%';
