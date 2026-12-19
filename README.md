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

## Configuration and run

Set the connection settings, a private Base64-encoded 32-byte JWT key, a separate 32-byte AES key, and a separate HMAC key of at least 32 bytes before starting the application. Do not commit credentials or keys.

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/chifaa_db"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "mustard"
$env:CHIFAA_JWT_SECRET = "<your Base64-encoded 32-byte key>"
$env:CHIFAA_ENCRYPTION_KEY = "<your separate Base64-encoded 32-byte key>"
$env:CHIFAA_PHONE_HASH_KEY = "<your separate Base64-encoded HMAC key>"
$env:CHIFAA_SMS_SIMULATED_CODE = "123456"
$env:CHIFAA_DISTRESS_KEYWORDS = "<comma-separated keywords supplied by CHIFAA>"
$env:CHIFAA_SAFETY_RESOURCES = "<safety instructions/resources supplied by CHIFAA>"
$env:CHIFAA_JWT_EXPIRATION_MS = "3600000"
.\mvnw.cmd spring-boot:run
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

The simulated SMS challenge and TOTP challenge are stored in process memory, so use a single backend instance; production deployment should use a shared short-lived challenge store and a real SMS provider. HTTPS must be configured at deployment (for example, at a TLS-terminating reverse proxy). The app still needs end-to-end/mobile UI integration and a database-backed integration test run.

The brief references catalogue codes AT-007, AT-022, AT-032, AT-044, and AT-073 without providing their allowed values. The schema leaves those value sets open rather than inventing catalogue entries; add the official values and corresponding validation when the catalogue is available.
