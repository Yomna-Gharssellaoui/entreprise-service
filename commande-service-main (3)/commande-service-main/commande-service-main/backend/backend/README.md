# Team Management Backend (Spring Boot)

Spring Boot 3 service that powers the team-management platform. It mirrors the former NestJS API (same routes, same request/response models) while relying on Spring Security, JPA, and MySQL.

## Tech Stack

- Java 21 + Spring Boot 3 (Web, Security, Validation, Data JPA, Mail)
- JWT (HS256 via `jjwt`)
- MySQL 8+ with Hibernate ORM
- PDF generation with Apache PDFBox, Excel export with Apache POI, CSV via Apache Commons CSV

## Configuration

You can configure the service either by exporting environment variables, or by copying `.env.example` to `.env` in this folder. On startup, the application will load `.env` (KEY=VALUE) into system properties if those keys are not already provided by the environment.

Environment variables map directly to Spring properties:

| Variable | Purpose | Default |
| --- | --- | --- |
| `PORT` | HTTP port | `3001` |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | MySQL connection | `localhost`, `3306`, `mini_erp_team`, `root`, `` |
| `DB_DDL_AUTO` | Hibernate schema mode (`validate`, `update`, `none`...) | `update` |
| `DB_LOGGING` | Enable SQL logs (`true`/`false`) | `false` |
| `JWT_SECRET` | HMAC secret (min 32 chars) | `super-secret` |
| `JWT_EXPIRATION_SECONDS` | Token lifetime in seconds | `3600` |
| `CORS_ORIGINS` | Comma list of allowed origins (`*` for any) | `*` |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USER`, `MAIL_PASSWORD`, `MAIL_FROM` | SMTP settings | unset/`no-reply@example.com` |

## Running Locally

1. Ensure Java 21 is installed. Maven Wrapper is provided (`./mvnw`).
2. Install dependencies & build:
   ```bash
   cd backend
   ./mvnw clean install
   ```
3. Launch the API:
   ```bash
   ./mvnw spring-boot:run
   ```
4. The service listens on `http://localhost:3001/api/team-management` and exposes the same endpoints as the previous NestJS backend.

## Useful Commands

- `mvn test` – run the test suite (placeholder until tests are added)
- `mvn spring-boot:run -Dspring-boot.run.profiles=dev` – start with a custom profile

## Notes

- JWTs issued under the old backend remain valid as long as `JWT_SECRET` and expiration settings are unchanged.
- All database schemas are compatible with the prior TypeORM models (UUIDs stored as `CHAR(36)`), so no migration is required beyond applying Hibernate's `update` strategy.
- PDF/Excel exports now stream from Spring MVC but keep filenames and MIME types identical to the NestJS implementation.
