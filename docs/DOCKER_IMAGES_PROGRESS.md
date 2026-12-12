# Docker Images Migration Progress

**Goal:** Replace Docker Compose orchestration with independently built and run database, backend, and frontend images.

**Status:** All planned build, startup, connectivity, and database-persistence checks are complete.

## Completed

- [x] Added `database/Dockerfile` based on PostgreSQL 17 with a health check.
- [x] Kept the existing backend and frontend Dockerfiles.
- [x] Built and verified `ems-database:17`, `ems-backend:latest`, and `ems-frontend:latest`.
- [x] Removed `compose.yaml` and updated the README and setup/run guides.
- [x] Configured services from the existing local `.env` without copying secrets into this document.
- [x] Started all three containers and verified the UI and API proxy.
- [x] Recreated the PostgreSQL container with its data volume attached and verified database state persisted.
- [x] Confirmed UI access and admin login still work after the database restart.

## Commands run and why

Run these commands from the project root (`employee-management-system`).

### 1. Build the three independent images

**Why:** Produces a separate versionable/deployable image for PostgreSQL, the Spring Boot backend, and the Angular frontend.

```bash
docker build -t ems-database:17 ./database
docker build -t ems-backend:latest ./backend
docker build -t ems-frontend:latest ./frontend
```

**Result:** All three images built successfully. `compose.yaml` was removed, and the README and setup/run guides were updated to use standalone images.

### 2. Load local configuration

**Why:** Makes the database and application settings from `.env` available to the following Docker commands without putting their secret values in this file.

```bash
set -a
source .env
set +a
```

### 3. Create a shared network and persistent database volume

**Why:** Lets containers resolve one another by name and keeps PostgreSQL data outside the database container. These were new resources; pre-existing stopped containers and volumes were left untouched.

```bash
docker network create ems-network
docker volume create ems-postgres-data
```

### 4. Start PostgreSQL and wait for readiness

**Why:** Starts the database image with the configured database credentials, publishes the PostgreSQL port, and attaches the persistent volume. The health check confirms PostgreSQL accepts connections before starting the backend.

```bash
docker run -d --name postgres --network ems-network --network-alias postgres \
  -p 5432:5432 \
  -e POSTGRES_DB="$DB_NAME" \
  -e POSTGRES_USER="$DB_USERNAME" \
  -e POSTGRES_PASSWORD="$DB_PASSWORD" \
  -v ems-postgres-data:/var/lib/postgresql/data \
  ems-database:17

until [ "$(docker inspect -f '{{.State.Health.Status}}' postgres)" = healthy ]; do
  sleep 2
done
```

**Result:** PostgreSQL reported `healthy`.

### 5. Start backend and frontend

**Why:** Connects the backend to PostgreSQL by its network alias, passes application settings from `.env`, and gives frontend Nginx a `backend` network alias for `/api` proxy requests.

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

**Result:** All three containers started. Open the UI at `http://localhost:4200`; the backend is published at `http://localhost:8080`.

### 6. Verify UI, API proxy, and configured admin login

**Why:** Checks that Nginx serves the Angular app, forwards API requests to the backend, and the configured credentials authenticate successfully. The Python snippet JSON-encodes credentials from the environment rather than printing them.

```bash
curl -sS -o /dev/null -w '%{http_code}\n' http://localhost:4200/

python3 -c 'import json, os; print(json.dumps({"username": os.environ["EMS_ADMIN_USERNAME"], "password": os.environ["EMS_ADMIN_PASSWORD"]}))' |
  curl -sS -o /dev/null -w '%{http_code}\n' \
    -H 'Content-Type: application/json' \
    --data-binary @- \
    http://localhost:4200/api/auth/login
```

**Result:** UI returned HTTP `200`; admin login through the frontend API proxy returned HTTP `200`.

### 7. Verify database persistence across container recreation

**Why:** Records the migrated `roles` row count, removes only the PostgreSQL container, and starts it again with the same named volume. Matching row counts demonstrate that database state lived in the volume rather than the container.

```bash
before=$(docker exec postgres psql -U "$DB_USERNAME" -d "$DB_NAME" -tAc \
  "SELECT count(*) FROM roles")
docker rm -f postgres

docker run -d --name postgres --network ems-network --network-alias postgres \
  -p 5432:5432 \
  -e POSTGRES_DB="$DB_NAME" \
  -e POSTGRES_USER="$DB_USERNAME" \
  -e POSTGRES_PASSWORD="$DB_PASSWORD" \
  -v ems-postgres-data:/var/lib/postgresql/data \
  ems-database:17

until [ "$(docker inspect -f '{{.State.Health.Status}}' postgres)" = healthy ]; do
  sleep 2
done

after=$(docker exec postgres psql -U "$DB_USERNAME" -d "$DB_NAME" -tAc \
  "SELECT count(*) FROM roles")
test "$before" = "$after"
```

**Result:** The roles table contained 2 rows before and after the database container was recreated. The frontend returned HTTP `200` and admin login returned HTTP `200` after the restart as well.

## Current state

The `postgres`, `backend`, and `frontend` containers are running on `ems-network`. Database files are in the `ems-postgres-data` volume. The local `.env` contains configuration and is not included in this document.

To stop and remove the containers while preserving database data:

```bash
docker rm -f frontend backend postgres
docker network rm ems-network
```

Only remove the persistent data if you intentionally want to permanently delete the database:

```bash
docker volume rm ems-postgres-data
```
