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
- Docker Desktop or Docker Engine

## Build Docker Images

```bash
cp .env.example .env
# Replace the example database, admin, and JWT secrets in .env.
docker build -t ems-database:17 ./database
docker build -t ems-backend:latest ./backend
docker build -t ems-frontend:latest ./frontend
```

The images are independent and can be built, tagged, and deployed separately. The database image is based on PostgreSQL 17; Flyway applies the schema migrations from the backend when it starts.

## Run All Images

Create a network and persistent database volume, then load the configured environment:

```bash
docker network create ems-network
docker volume create ems-postgres-data
set -a
source .env
set +a
```

Start PostgreSQL and wait for its health check to pass:

```bash
docker run -d --name postgres --network ems-network --network-alias postgres \
  -p 5432:5432 \
  -e POSTGRES_DB="$DB_NAME" \
  -e POSTGRES_USER="$DB_USERNAME" \
  -e POSTGRES_PASSWORD="$DB_PASSWORD" \
  -v ems-postgres-data:/var/lib/postgresql/data \
  ems-database:17

until [ "$(docker inspect -f '{{.State.Health.Status}}' postgres)" = healthy ]; do sleep 2; done
```

Start the backend and frontend containers on the same network. The frontend container name `backend` is used by Nginx to proxy `/api` requests:

```bash
docker run -d --name backend --network ems-network \
  -p 8080:8080 \
  -e DB_URL="jdbc:postgresql://postgres:5432/$DB_NAME" \
  -e DB_USERNAME -e DB_PASSWORD \
  -e EMS_ADMIN_USERNAME -e EMS_ADMIN_PASSWORD -e JWT_SECRET \
  -e CORS_ALLOWED_ORIGIN -e SERVER_PORT=8080 \
  ems-backend:latest

docker run -d --name frontend --network ems-network \
  -p 4200:80 \
  ems-frontend:latest
```

Open `http://localhost:4200`; the API is also available at `http://localhost:8080`. Inspect logs with `docker logs -f backend` (or replace `backend` with `frontend` or `postgres`).

Stop and remove the containers while preserving database data:

```bash
docker rm -f frontend backend postgres
docker network rm ems-network
```

The `ems-postgres-data` volume persists independently. Removing it with `docker volume rm ems-postgres-data` permanently deletes the database.

## Run Applications Locally (Optional)

Start the database image using the PostgreSQL `docker run` command above. Export variables from `.env`, then run `mvn spring-boot:run` from `backend/` and `npm start` from `frontend/`.


## Test

```bash
cd backend
mvn test
```

```bash
cd frontend
npm run build
```
