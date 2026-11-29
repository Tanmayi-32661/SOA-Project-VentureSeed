# Deployment

## Local demo
Run MySQL with Docker, then start Eureka, services and Gateway.

## Dockerizing

Each Spring Boot service has its own `Dockerfile` and `.dockerignore`:

| Service | Dockerfile directory | Local container port |
|---|---|---:|
| Eureka Server | `eureka-server` | 8761 |
| API Gateway | `api-gateway` | 8080 |
| Auth Service | `auth-service` | 8081 |
| Campaign Service | `campaign-service` | 8082 |
| Contribution Service | `contribution-service` | 8083 |
| Payment Service | `payment-service` | 8084 |

Build each image with its service directory as the Docker build context, for
example:

```powershell
docker build -t ventureseed-auth .\auth-service
```

The repository-root `render.yaml` defines these Docker services, their
environment wiring, a managed PostgreSQL database, and shared generated
secrets. The frontend Dockerfile is under `VentureSeed-Frontend`; Render gets
its `VITE_API_BASE_URL` build argument from the API Gateway's public URL.
Database services construct a PostgreSQL JDBC URL from Render's database
connection properties at container startup. Their local MySQL defaults remain
available when running outside Render.

## Deploy on Render

1. Push the repository root, including `render.yaml`, to GitHub.
2. In Render, choose **New → Blueprint**, connect the repository and select the
   branch containing the Blueprint.
3. Review the proposed services and database, then deploy the Blueprint.
4. After the deploys are healthy, open the `ventureseed-frontend` URL and test
   the application. The frontend build receives the public URL of
   `ventureseed-api` automatically.

The Blueprint uses one managed PostgreSQL database for this demonstration;
the service tables have distinct names. Use separate databases if strict
database-per-service isolation is required. The database uses Render's
`basic-256mb` plan, and backend private services plus the public gateway use
paid `starter` plans. Review Render's current charges before deploying. The
frontend is on the Free plan and may spin down when idle. All services are
configured for the Oregon region; keep them together so private networking
works.

## Cloud
For a college demo, one VM can host:
- Eureka
- Gateway
- Auth
- Campaign x2
- Contribution
- Payment
- MySQL

Run two Campaign Service instances with different ports. Eureka registration plus
`lb://CAMPAIGN-SERVICE` gives client-side load balancing.

For a real production deployment use managed MySQL, HTTPS, secret storage,
container orchestration, centralized logs/metrics, and a real payment provider.
