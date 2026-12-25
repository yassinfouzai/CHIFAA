# CHIFAA backend

## Requirements

- Java 17
- PostgreSQL 13 or later
- Maven Wrapper (`mvnw.cmd`)

## Database setup

Create a PostgreSQL database named `chifaa_db`, then run the schema script from the project root:

```powershell
psql -U postgres -d chifaa_db -f database\chifaa_schema.sql
```

The application uses Hibernate `validate`; it checks the schema but does not create or migrate tables.
For an existing database created from the earlier project schema, apply `database\migrations\V2__staff_mfa_secret.sql` before starting the updated backend.

## Synthetic demo dataset

After applying the schema, load the repeatable synthetic dataset:

```powershell
psql -U postgres -d chifaa_db -f database\seed_demo_dataset.sql
```

The script seeds 200 pseudonymous users, 50 explicitly fictional **draft** content placeholders, 30 clearly labeled fictional services, 500 fictional chat messages, and the supporting consent, health-profile, check-in, session, and language rows. It contains no identities, phone numbers, real service contacts, or clinically approved content. Do not use this dataset to represent real patients or as medical information.

The SQL uses deterministic IDs and can be re-run safely. Its transaction verifies that all required seeded row counts exist before committing. Seeded users have no `identities` row because portable SQL cannot encrypt their phone numbers using the private, environment-specific application keys. Create test login accounts through the registration API using the configured simulated SMS code.

## Configuration and run

Set the connection settings, a private Base64-encoded 32-byte JWT key, a separate 32-byte AES key, and a separate HMAC key of at least 32 bytes before starting the application. Do not commit credentials or keys.

```cmd
set DB_URL=jdbc:postgresql://localhost:5432/chifaa_db
set DB_USERNAME=postgres
set DB_PASSWORD=mustard
set CHIFAA_JWT_SECRET=rt0deOHK7y1qTIyTW6zJ8V5Xlr7PW+xjGIFKyp5tqdY=
set CHIFAA_ENCRYPTION_KEY=/a07RG2DHp+/U8deynVGaxnHXXza8gmZTd3J97FnLKE=
set CHIFAA_PHONE_HASH_KEY=YsNZwmwDlM1QU9JUXah3goPOAEtcJK/b4ICsLSk3YJs=
set CHIFAA_SMS_SIMULATED_CODE=123456
set CHIFAA_DISTRESS_KEYWORDS=testdistress
set CHIFAA_SAFETY_RESOURCES=PLACEHOLDER - resources to be supplied by the CHIFAA team
set CHIFAA_JWT_EXPIRATION_MS=3600000
set CHIFAA_SSL_PASSWORD=changeit
mvnw.cmd spring-boot:run
```

Run the backend unit tests that do not require a live PostgreSQL connection with:

```powershell
.\mvnw.cmd "-Dtest=UserServiceTest,ContentManagementServiceTest,IdentityProtectionServiceTest,AccessControlServiceTest,ChatServiceTest,StaffAuthServiceTest" test
```

## API overview

- Patient registration and simulated SMS login: `/api/auth/**` (request a registration code, register with that code, or request a login code and verify it)
- Staff password + TOTP login: `/api/staff/auth/**`
- Patient profile, consent, health, chat, content, surveys, games, export, and deletion requests: `/api/users/{userPid}/...`
- Service directory: `/api/directory`
- Staff back office: `/api/backoffice/**`
- OpenAPI UI: `/swagger-ui.html`

Patient routes require the patient's own bearer token. Back-office routes are role-protected. Provision the initial Admin account directly in the database with a BCrypt password hash, then call `POST /api/staff/auth/mfa/setup` with that login and password and enroll the returned secret in an authenticator app. Keep the TOTP secret private. Subsequent staff accounts can enroll with the same setup route; an Admin can reset another staff member's MFA using `POST /api/backoffice/staff/{staffId}/mfa`.

The SMS code is intentionally simulated and supplied with `CHIFAA_SMS_SIMULATED_CODE`; the current implementation does not send real SMS. Distress keywords and approved safety instructions must be supplied by the CHIFAA team through `CHIFAA_DISTRESS_KEYWORDS` and `CHIFAA_SAFETY_RESOURCES`.

## Current implementation limits

The simulated SMS challenge and TOTP challenge are stored in process memory, so use a single backend instance; production deployment should use a shared short-lived challenge store and a real SMS provider. HTTPS must be configured at deployment (for example, at a TLS-terminating reverse proxy). The Android client now has M2–M7 UI/API integration; end-to-end mobile/server and database-backed integration tests still need to be run against a configured deployment.

The brief references catalogue codes AT-007, AT-022, AT-032, AT-044, and AT-073 without providing their allowed values. The schema leaves those value sets open rather than inventing catalogue entries; add the official values and corresponding validation when the catalogue is available.
