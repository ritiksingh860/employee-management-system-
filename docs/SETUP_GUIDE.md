# Setup Guide

## PostgreSQL with Docker

Install and start Docker Desktop (or Docker Engine with Compose). From the project root:

```bash
cp .env.example .env
# Edit .env and replace all example passwords/secrets.
docker compose up -d postgres
```

PostgreSQL 17 runs in a container on port 5432. Docker Compose stores database files in the named volume `ems-postgres-data`; a local PostgreSQL server and `psql` are not required.

## Run All Services in Docker

Run from the project root:

```bash
docker compose up --build -d
```

Open `http://localhost:4200`. The frontend container serves Angular through Nginx and forwards `/api` to the backend container. The backend is also exposed at `http://localhost:8080`.

```bash
docker compose ps
docker compose logs -f backend
```

To stop the database without removing its data, use `docker compose down` from the project root. `docker compose down -v` also removes the persistent database volume and all data in it.

## Run Backend and Frontend Locally (Optional)

Start the database with `docker compose up -d postgres`. Load `.env` variables in the backend shell (`set -a; source .env; set +a`), then run `mvn spring-boot:run` from `backend/`. Run `npm install && npm start` from `frontend/`.

## Initial Admin

Set `EMS_ADMIN_USERNAME` and `EMS_ADMIN_PASSWORD`, then start the backend. The initializer hashes the password with BCrypt and creates `ROLE_ADMIN` once. It does not expose a public registration endpoint.
