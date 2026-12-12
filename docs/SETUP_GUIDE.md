# Setup Guide

## Build Images

Install and start Docker Desktop (or Docker Engine). From the project root:

```bash
cp .env.example .env
# Edit .env and replace all example passwords/secrets.
docker build -t ems-database:17 ./database
docker build -t ems-backend:latest ./backend
docker build -t ems-frontend:latest ./frontend
```

Each service is built as an independent image. The database image is PostgreSQL 17 with a container health check; Flyway in the backend owns schema migrations.

## Run All Services

Create a shared network and persistent database volume, then load settings from `.env`:

```bash
docker network create ems-network
docker volume create ems-postgres-data
set -a
source .env
set +a
```

Start PostgreSQL:

```bash
docker run -d --name postgres --network ems-network --network-alias postgres \
  -p 5432:5432 \
  -e POSTGRES_DB="$DB_NAME" -e POSTGRES_USER="$DB_USERNAME" \
  -e POSTGRES_PASSWORD="$DB_PASSWORD" \
  -v ems-postgres-data:/var/lib/postgresql/data \
  ems-database:17
```

Wait for `docker inspect -f '{{.State.Health.Status}}' postgres` to report `healthy`, then run the backend and frontend:

```bash
docker run -d --name backend --network ems-network -p 8080:8080 \
  -e DB_URL="jdbc:postgresql://postgres:5432/$DB_NAME" \
  -e DB_USERNAME -e DB_PASSWORD \
  -e EMS_ADMIN_USERNAME -e EMS_ADMIN_PASSWORD -e JWT_SECRET \
  -e CORS_ALLOWED_ORIGIN -e SERVER_PORT=8080 \
  ems-backend:latest

docker run -d --name frontend --network ems-network -p 4200:80 ems-frontend:latest
```

Open `http://localhost:4200`. Nginx forwards `/api` requests to the container named `backend`; the backend is also exposed at `http://localhost:8080`.

View logs with `docker logs -f backend`. To stop and remove the containers while preserving database data, run `docker rm -f frontend backend postgres` and `docker network rm ems-network`. The named volume `ems-postgres-data` remains; deleting it permanently removes the database.

## Run Backend and Frontend Locally (Optional)

Start PostgreSQL using the database `docker run` command above. Load `.env` variables in the backend shell (`set -a; source .env; set +a`), then run `mvn spring-boot:run` from `backend/`. Run `npm install && npm start` from `frontend/`.

## Initial Admin

Set `EMS_ADMIN_USERNAME` and `EMS_ADMIN_PASSWORD`, then start the backend. The initializer hashes the password with BCrypt and creates `ROLE_ADMIN` once. It does not expose a public registration endpoint.
