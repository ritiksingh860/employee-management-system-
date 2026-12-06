# Employee Management System

A full-stack employee management application built with Angular 20, Java 21, Spring Boot 3.5, PostgreSQL 17, Spring Security, JWT, and Flyway.

## Structure

- `backend/` - Spring Boot REST API
- `frontend/` - Angular standalone application
- `database/migrations/` - database migration reference
- `docs/` - setup and API documentation

## Prerequisites

- Java 21
- Maven 3.9+
- Node.js 20+ and npm
- Docker Desktop or Docker Engine with Docker Compose

## Database with Docker

```bash
cp .env.example .env
# Edit .env and replace the example database, admin, and JWT secrets.
docker compose up -d postgres
```

Docker Compose starts PostgreSQL 17 and persists its data in the `ems-postgres-data` volume. No local PostgreSQL installation or `psql` command is needed. Flyway applies `backend/src/main/resources/db/migration/V1__create_employee_management_schema.sql` when the backend starts. Hibernate validates the schema; it does not create or update it.

## Environment

Copy `.env.example` to `.env` and replace the example secrets. Load the settings into the backend shell:

```bash
set -a
source .env
set +a
```

The first backend run creates the initial admin only when `EMS_ADMIN_USERNAME` and `EMS_ADMIN_PASSWORD` are set and no matching account exists.

## Run Everything with Docker

From the project root, after creating and configuring `.env`:

```bash
docker compose up --build -d
```

Open `http://localhost:4200`. The Angular app is served by Nginx and proxies `/api` requests to the Spring Boot container. The API is also available on `http://localhost:8080`.

View container status and logs:

```bash
docker compose ps
docker compose logs -f backend
```

Stop the app containers with `docker compose down`. The PostgreSQL data volume is preserved. To also erase its persisted database, run `docker compose down -v` (this permanently deletes the EMS database volume).

## Run Applications Locally (Optional)

Start PostgreSQL with `docker compose up -d postgres`. Export variables from `.env`, then run `mvn spring-boot:run` from `backend/` and `npm start` from `frontend/`.


## Test

```bash
cd backend
mvn test
```

```bash
cd frontend
npm run build
```
