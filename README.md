# Mini CRM: Lead & Pipeline Management System

![CI](https://github.com/Aman-Dev101/mini-crm/actions/workflows/ci.yml/badge.svg)

A full-stack CRM for tracking accounts, contacts and deals through a sales pipeline
(Lead, Qualified, Won/Lost). Sales reps work with their own records, admins see everything.
Built with Spring Boot, PostgreSQL, JWT authentication and a React front end.

![Dashboard](docs/screenshots/dashboard.png)

## Features

- **Deal pipeline board:** drag and drop (or use buttons) to move deals through
  Lead, Qualified and Won/Lost. Only valid moves are allowed.
- **Accounts, contacts and deals:** create, edit, delete, search, filter and paginate.
- **Activity timeline:** log calls, emails, meetings and notes on each deal.
- **Dashboard:** deals and value per stage (chart), win rate, and the deals closing soonest.
- **Authentication and roles:** JWT login with BCrypt-hashed passwords. Admins manage users and
  see all data. Sales reps see and edit only their own accounts, deals and related records.

## Screenshots

| Pipeline board | Deal details and timeline |
|---|---|
| ![Pipeline](docs/screenshots/pipeline.png) | ![Deal details](docs/screenshots/deal-details.png) |

| Accounts | Login |
|---|---|
| ![Accounts](docs/screenshots/accounts.png) | ![Login](docs/screenshots/login.png) |

Drag and drop in action: ![Drag and drop](docs/screenshots/drag-and-drop.gif)

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React, React Router, Vite (plain CSS, no UI library) |
| Backend | Java 21, Spring Boot 4, Spring Web, Spring Data JPA, Spring Security (OAuth2 resource server, JWT), Bean Validation |
| Database | PostgreSQL |
| Testing | JUnit 5, Mockito, AssertJ |
| Tooling | Maven, npm, GitHub Actions |

## Architecture

```mermaid
flowchart LR
    UI["React app<br/>(Vite, React Router)"] -->|"REST + JWT"| SEC["Spring Security<br/>(JWT validation)"]
    SEC --> C["Controllers<br/>(HTTP, validation)"]
    C --> S["Services<br/>(business rules, access control)"]
    S --> R["Repositories<br/>(Spring Data JPA)"]
    R --> DB[("PostgreSQL")]
```

## Database design

```mermaid
erDiagram
    USERS ||--o{ ACCOUNTS : owns
    USERS ||--o{ DEALS : owns
    USERS ||--o{ ACTIVITIES : logs
    ACCOUNTS ||--o{ CONTACTS : has
    ACCOUNTS ||--o{ DEALS : has
    CONTACTS |o--o{ DEALS : "primary contact"
    DEALS ||--o{ ACTIVITIES : has
```

Schema: [`db/schema.sql`](db/schema.sql). It uses foreign keys with explicit delete rules, check
constraints (roles, stages, activity types, non-negative amounts) and 8 indexes covering foreign
keys, the `(owner_id, stage)` pipeline filter, and case-insensitive name search.

## Business rules

**Pipeline stages.** A new deal always starts as Lead. The server rejects any other move with `409 Conflict`:

```
LEAD -> QUALIFIED -> WON
  \          \
   -> LOST    -> LOST        (WON and LOST are final)
```

**Access control.**

| | Admin | Sales rep |
|---|---|---|
| Accounts, contacts, deals, activities | All records | Only records they own, or that belong to their accounts and deals |
| Assign a record to another user | Yes | No (`403`) |
| Open someone else's record | Yes | `404`, so ids are not revealed |
| User management (`/api/users`) | Yes | No (`403`) |

## API overview

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/login`, `GET /api/auth/me` |
| Users (admin) | `GET /api/users`, `POST /api/users` |
| Accounts | `GET /api/accounts`, `POST /api/accounts`, `GET/PUT/DELETE /api/accounts/{id}` |
| Contacts | `GET /api/contacts` (filter by `accountId`, `search`), `POST /api/contacts`, `GET/PUT/DELETE /api/contacts/{id}` |
| Deals | `GET /api/deals` (filter by `stage`, `accountId`, `search`), `POST /api/deals`, `GET/PUT/DELETE /api/deals/{id}`, `PATCH /api/deals/{id}/stage` |
| Activities | `GET/POST /api/deals/{id}/activities`, `PUT/DELETE /api/activities/{id}` |
| Dashboard | `GET /api/dashboard` |

25 endpoints in total. All list endpoints are paginated. Import
[`docs/mini-crm.postman_collection.json`](docs/mini-crm.postman_collection.json) into Postman
to try them.

## Getting started

Requirements: JDK 21+, Maven 3.9+, Node 20.19+ (or 22.12+), PostgreSQL 16+ (developed on 19).

**1. Database**

```bash
psql -U postgres -c "CREATE USER crm_user WITH PASSWORD 'crm_pass';"
psql -U postgres -c "CREATE DATABASE minicrm OWNER crm_user;"
psql -U crm_user -d minicrm -f db/schema.sql

# optional demo data
psql -U crm_user -d minicrm -f db/dev-seed.sql
psql -U crm_user -d minicrm -f db/dev-seed-contacts.sql
psql -U crm_user -d minicrm -f db/dev-seed-deals.sql
psql -U crm_user -d minicrm -f db/dev-seed-activities.sql
```

**2. Backend configuration**

Copy `backend/src/main/resources/application-local.properties.example` to
`application-local.properties` in the same folder (it is git-ignored) and set:

- `app.jwt.secret`: a random base64 key of at least 32 bytes.
  Generate one with `openssl rand -base64 48`, or in PowerShell:
  `$b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)`
- `app.dev.password`: the password for the two demo users. On startup (local profile only) the app
  gives `admin@crm.local` and `rep@crm.local` this password.

**3. Run**

```bash
cd backend
mvn spring-boot:run          # API on http://localhost:8080

cd frontend
npm install
npm run dev                  # app on http://localhost:5173
```

Sign in as `admin@crm.local` (admin) or `rep@crm.local` (sales rep) with your `app.dev.password`.
In development, Vite proxies `/api` to the backend, so no CORS setup is needed.

## Tests

```bash
cd backend && mvn test            # 41 tests
cd frontend && npm run lint && npm run build
```

40 of the backend tests are unit tests (JUnit 5, Mockito) covering the pipeline rules, access
control, dashboard totals, deal service rules and JWT handling. They need no database. The
remaining test loads the whole application context and needs PostgreSQL and the local
configuration, so CI runs the 40 unit tests plus the frontend lint and build.

## Project structure

```
backend/   Spring Boot API (controller, service, repository, dto, entity, security, config)
frontend/  React app (pages, components, auth, api client)
db/        Schema and demo seed data
docs/      Screenshots and Postman collection
```

## Design decisions

- **DTOs instead of entities in responses:** no lazy-loading surprises, and fields such as the
  password hash can never leak.
- **Access control in the service layer:** a new controller cannot bypass the rules.
- **404 instead of 403 for other people's records:** the API does not reveal which ids exist.
- **Specifications for filters:** optional filters combine dynamically without a query per combination.
- **`@EntityGraph` on list queries:** avoids N+1 queries.
- **One aggregate query for the dashboard:** the database counts and sums, not the application.
- **Stateless JWT (HS256):** no server-side sessions. The signing key lives only in local configuration.
- **Stage rules in one place:** the `DealStage` enum is the source of truth, and the UI only mirrors it.

## Known limitations and next steps

- The user's role is read from the token, so a role change takes effect when the token expires (60 minutes).
- The token is kept in `localStorage`. An `httpOnly` cookie with CSRF protection would be safer.
- No refresh tokens, audit log or password reset.
- No integration tests against a real database (Testcontainers would fit) and no frontend tests yet.
- No Docker setup or deployment configuration.
- Amounts have no currency, and deal columns show at most 100 deals each.

---

Built by [Aman Mishra](https://github.com/Aman-Dev101).     