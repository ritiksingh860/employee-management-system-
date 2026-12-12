# Kubernetes Deployment Progress

**Goal:** Deploy the existing database, backend, and frontend images as separate Kubernetes workloads, loading application settings from Kubernetes ConfigMaps and Secrets.

**Status:** Complete. The local Minikube deployment is running and has passed UI, login, and database-persistence checks.

## Completed

- [x] Added separate Kubernetes resource files for PostgreSQL, backend, and frontend under `k8s/`.
- [x] Added a ConfigMap for non-sensitive application configuration.
- [x] Added a sample environment file for credentials; the real `k8s/secrets.env` is git-ignored.
- [x] Configured PostgreSQL storage with a PersistentVolumeClaim and startup/readiness/liveness probes.
- [x] Configured backend and frontend Services, deployments, and probes. The frontend is exposed on NodePort `30080`; Nginx routes `/api` to the `backend` Service.
- [x] Added `k8s/kustomization.yaml` to apply the resources together.
- [x] Rendered the manifests successfully with `kubectl kustomize k8s`.
- [x] Confirmed that Docker images `ems-database:17`, `ems-backend:latest`, and `ems-frontend:latest` have already been built.
- [x] Left the existing Docker progress file and Docker containers unchanged.
- [x] Installed `kubectl` and Minikube with Homebrew (`kubectl` 1.37.4, Minikube 1.39.0).
- [x] Started Minikube with Docker and confirmed its node is Ready.
- [x] Set CORS origins for local port-forward access on ports 4200 and 44200.
- [x] Created the git-ignored `k8s/secrets.env` from the existing local `.env` and applied Kubernetes Secret `ems-secrets` without displaying credential values.
- [x] Loaded all three Docker images into Minikube.
- [x] Applied the Kustomize resources, including the ConfigMap, three Deployments, Services, and database PVC.
- [x] Confirmed all three Deployments rolled out and all pods are Ready.
- [x] Verified the frontend and admin login through the Kubernetes API proxy both return HTTP `200`.
- [x] Recreated the PostgreSQL pod and confirmed the two seeded role rows persisted on the PVC.

## Pending

None for the local deployment. Further deployment to a remote Kubernetes cluster would require publishing these images to a registry and configuring that cluster's credentials and storage.

## Commands run and why

Run commands from the repository root (`employee-management-system`). Homebrew installed `kubectl` 1.37.4 and Minikube 1.39.0. Minikube is running with the Docker driver and `kubectl` context `minikube`; the node reports Ready. The commands below document the completed setup and can be used to reproduce it.

### 1. Install Kubernetes CLI and Minikube with Homebrew (completed)

**Why:** `kubectl` is the Kubernetes command-line client used to validate and apply manifests. Minikube provides a local Kubernetes cluster for development.

```bash
brew install kubectl
brew install minikube
```

Verify the installations:

```bash
brew list --versions kubectl minikube
kubectl version --client
minikube version
```

### 2. Start the local cluster and confirm the context (completed)

**Why:** Starts a single-node Kubernetes cluster using the running Docker Desktop engine, then confirms `kubectl` is targeting that local cluster.

```bash
minikube start --driver=docker
kubectl config current-context
kubectl get nodes
```

**Result:** Context is `minikube` and node `minikube` is Ready.

### 3. Confirm the Kubernetes context (completed)

**Why:** Prevents applying resources to an unintended cluster. Stop if the listed/current context is not the cluster where you intend to deploy.

```bash
kubectl config get-contexts
kubectl config current-context
```

### 4. Create the local secrets file (completed)

**Why:** Kubernetes workloads need database and admin credentials plus the JWT signing key. The example contains placeholders only; replace them locally. `k8s/secrets.env` is excluded by `.gitignore`, and its values must not be committed.

For this deployment, the ignored local `k8s/secrets.env` was created from the matching credential entries in `.env`, without printing their values:

```bash
awk -F= '/^(DB_USERNAME|DB_PASSWORD|EMS_ADMIN_USERNAME|EMS_ADMIN_PASSWORD|JWT_SECRET)=/ {print}' .env > k8s/secrets.env
chmod 600 k8s/secrets.env
```

For future use, edit `k8s/secrets.env` locally and replace any sample values with strong secrets.

### 5. Create or update the Kubernetes Secret (completed)

**Why:** Passes credentials to the cluster as a Secret without placing values in the command line or deployment manifests. The generated YAML is piped directly to `kubectl apply`, rather than printed.

```bash
kubectl create secret generic ems-secrets \
  --from-env-file=k8s/secrets.env \
  --dry-run=client -o yaml |
  kubectl apply -f -
```

**Result:** Secret `ems-secrets` was created in the Minikube `default` namespace. Kubernetes Secrets are not automatically encrypted at rest in every cluster. For production, use the cluster's secret-encryption configuration or an external secret manager.

### 6. Load the already-built images into Minikube (completed)

**Why:** A Minikube node uses its own container image store. Loading the images makes the existing local images available to the Kubernetes Deployments without pushing them to a registry.

```bash
minikube image load ems-database:17
minikube image load ems-backend:latest
minikube image load ems-frontend:latest
```

### 7. Apply the ConfigMap, PVC, Services, and Deployments (completed)

**Why:** `kustomization.yaml` collects all service resources into one declarative apply. The ConfigMap provides non-sensitive settings; Deployments load it and `ems-secrets` into their container environments.

```bash
kubectl apply -k k8s/
```

The ConfigMap currently sets `DB_NAME` and the matching internal `DB_URL` to `employee_management`, `SERVER_PORT` to `8080`, and CORS origins for local ports 4200 and 44200. Port 44200 avoids conflicting with the standalone Docker frontend already using port 4200. If changing the database name, update both `DB_NAME` and `DB_URL` in `k8s/configmap.yaml`.

The manifests use local image tags with `imagePullPolicy: IfNotPresent`. This works when deploying to Docker Desktop Kubernetes with the images built in Docker Desktop. For another cluster, make the images available to that cluster (or push them to a registry and update the image names in the service manifests).

**Result:** Resources were created and the PostgreSQL PVC is `Bound`.

### 8. Wait for services and inspect cluster resources (completed)

**Why:** Confirms each deployment becomes available and that PostgreSQL received persistent storage before testing the application.

```bash
kubectl rollout status deployment/postgres --timeout=180s
kubectl rollout status deployment/backend --timeout=180s
kubectl rollout status deployment/frontend --timeout=180s
kubectl get pods,services,pvc
```

**Result:** The `postgres`, `backend`, and `frontend` Deployments each rolled out; all three pods are `Running` and `Ready`.

If a rollout fails, inspect the affected pod and its logs before retrying:

```bash
kubectl describe pods
kubectl logs deployment/postgres
kubectl logs deployment/backend
kubectl logs deployment/frontend
```

### 9. Verify the UI, API proxy, and login (completed)

**Why:** Checks that the NodePort serves the frontend and that frontend Nginx can reach the backend Service. The login request verifies the credentials configured in the Kubernetes Secret.

Forward the frontend Service to local port 44200. This avoids the standalone Docker frontend's port 4200 and matches the CORS origins in the ConfigMap:

```bash
kubectl port-forward service/frontend 44200:80
```

Keep that command running in a terminal, open `http://localhost:44200`, and use the same local URL for these checks:

```bash
curl -sS -o /dev/null -w '%{http_code}\n' http://localhost:44200/
```

To test admin login, load the local secret file into the shell and send its credentials through the frontend proxy. The Python snippet encodes the JSON request body and does not print the credentials:

```bash
set -a
source k8s/secrets.env
set +a

python3 -c 'import json, os; print(json.dumps({"username": os.environ["EMS_ADMIN_USERNAME"], "password": os.environ["EMS_ADMIN_PASSWORD"]}))' |
  curl -sS -o /dev/null -w '%{http_code}\n' \
    -H 'Content-Type: application/json' \
    --data-binary @- \
    http://localhost:44200/api/auth/login
```

**Result:** The frontend returned HTTP `200`, and admin login through its API proxy returned HTTP `200`.

### 10. Verify PostgreSQL persistence (completed)

**Why:** Restarts the database pod without deleting its PersistentVolumeClaim, then verifies that Flyway's seeded role rows remain.

```bash
kubectl delete pod -l app=postgres
kubectl wait --for=condition=Ready pod -l app=postgres --timeout=180s
kubectl exec deployment/postgres -- sh -c \
  'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -tAc "SELECT count(*) FROM roles"'
```

**Result:** The `roles` table returned `2` before and after the PostgreSQL pod was replaced. Do not delete the `postgres-data` PVC unless you intend to delete the database.

## Notes

- This Kubernetes deployment is separate from the existing standalone Docker containers and Docker progress tracker.
- Applying the manifests creates Kubernetes resources only; it does not stop or remove the standalone Docker containers.
- Database persistence depends on the cluster's default StorageClass supporting the requested 1Gi `ReadWriteOnce` PVC.
- A `kubectl port-forward service/frontend 44200:80` process is currently running to keep the Kubernetes UI available at `http://localhost:44200`. Stop that port-forward with Ctrl+C in its terminal when finished.
- The standalone Docker stack remains running separately; it uses port 4200 while the Kubernetes UI uses 44200.
