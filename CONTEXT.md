# CONTEXT.md — live project state (agent-maintained, keep short)

## Current
- Phase: P1
- Next task: P1-T2

## Repo layout (update when structure changes)
```
qlvatkpm/
  AGENTS.md CONTEXT.md PLAN.md RULES.md SPEC.md
  scripts/            # local MySQL init SQL & dev run/smoke scripts
  backend/            # Maven multi-module parent (Java 19, Spring Boot 3.3.x)
    common/           # shared lib (ApiResponse, errors, security headers, base classes)
    gateway/ auth-service/ catalog-service/ inventory-service/ cart-service/
    promotion-service/ order-service/ payment-service/ notification-service/
  front-end/          # customer-web + admin-web React microfrontends and shared packages
```

## Services (update status: todo | wip | done)
| Service | Port | DB schema | Status |
|---|---|---|---|
| gateway | 8080 | - | done |
| auth-service | 8081 | auth_db | wip |
| catalog-service | 8082 | catalog_db | todo |
| inventory-service | 8083 | inventory_db | todo |
| cart-service | 8084 | cart_db | todo |
| promotion-service | 8085 | promotion_db | todo |
| order-service | 8086 | order_db | todo |
| payment-service | 8087 | payment_db | todo |
| notification-service | 8088 | notification_db | todo |
| frontend | 5173 | - | todo |

## Implemented endpoints (append: `METHOD path — service`)
- `GET /actuator/health` — all 9 services (skeletons)
- Files (P0-T1): `backend/pom.xml`, `backend/common/pom.xml`, 9 service modules (`pom.xml`, `*Application.java`, `application.yml`, `*ApplicationTests.java`), `.gitignore`
- Files (P0-T2): `common` (`ApiResponse`, `ApiError`, `PageResponse`, `BaseEntity`, `ErrorCode`, exceptions, `GlobalExceptionHandler`, `InternalAuthFilter`, `UserContext`, `@RequireRole`, `BaseClient`, `CommonAutoConfiguration`) + 5 unit test classes
- Files (P0-T3): `scripts/init-mysql.sql`, `.env.example`
- Files (P0-T5): `docker-compose.yml` (MySQL 8.4, persistent volume, healthcheck), Docker init SQL mount; compose syntax validated.
- Files (P0-T4): `gateway` (`GatewaySecurityFilter`, `InternalBlockWebFilter`, `JwtTokenVerifier`, `PublicRouteMatcher`, `application.yml`, `GatewaySecurityTests`)
- Phase P0 Summary: Bootstrapped Java 19 + Spring Boot 3.3.5 Maven multi-module backend (`common`, `gateway`, 8 services), local MySQL/env setup, and verified `mvn clean verify` passes across all 11 artifacts.

## Implemented tables (append: `table — service — migration file`)
- `users`, `refresh_tokens`, `password_reset_tokens`, `addresses` — auth-service — Liquibase `db/changelog/changes/001-auth-tables.xml`

## Decisions (append: `date — decision — reason`)
- 2026-11-24 — Keep markdown docs (`AGENTS.md`, `CONTEXT.md`, `PLAN.md`, `RULES.md`, `SPEC.md`) at repo root instead of `docs/` — user preference.
- 2026-11-24 — Use Java 19 + Spring Boot 3.3.x (and modern libs like JHipster helpers/springdoc/MapStruct where helpful) — user preference.
- 2026-11-24 — Use Docker Compose for MySQL; use H2 (MySQL mode) for tests — user preference (updated 2026-12-06).
- 2026-11-24 — Seed initial admin with a transactional startup runner, hashing `ADMIN_PASSWORD` with BCrypt rather than embedding credentials in SQL.
- 2026-12-06 — Replace Flyway with Liquibase XML for schema migrations; split the frontend into customer-web and admin-web microfrontends.

## Known issues
- Maven tests are currently blocked because Maven Central access is denied by the environment; Maven can create its local cache under the workspace.
- Docker Compose syntax is valid; live MySQL startup still needs verification.
