# VentureSeed PS042 — Real-Time Microservices Crowdfunding Engine

This package provides the backend architecture for the VentureSeed frontend prototype:
- Eureka Service Discovery
- Spring Cloud API Gateway
- JWT authentication + BCrypt passwords
- Role-based access: BACKER / CREATOR / ADMIN
- Campaign Service
- Contribution Service
- Payment Service with safe mock payment processing
- OpenFeign inter-service communication
- Spring Cloud LoadBalancer
- STOMP/WebSocket real-time campaign updates
- MySQL database per service
- Docker Compose
- Postman collection
- A Base44-compatible frontend API adapter

## Services

| Service | Port |
|---|---:|
| Eureka Server | 8761 |
| API Gateway | 8080 |
| Auth Service | 8081 |
| Campaign Service | 8082 |
| Contribution Service | 8083 |
| Payment Service | 8084 |

## Quick start

### 1. Start MySQL + services

Install Java 17+, Maven 3.9+, and Docker Desktop.

```bash
docker compose up -d mysql
```

Then run each Spring Boot service in its folder:

```bash
mvn spring-boot:run
```

Start order:
1. eureka-server
2. auth-service
3. payment-service
4. campaign-service
5. contribution-service
6. api-gateway

Open:
- Eureka dashboard: http://localhost:8761
- Gateway status and API routes: http://localhost:8080
- Frontend load-balancer demo: http://localhost:5173/load-balancer

### JUnit tests

The backend modules use JUnit 5 and Spring Boot Test. From each service
directory, run:

```powershell
mvn test
```

The controller tests cover registration/login and JWT behavior, campaign
ownership and verification, contribution payment/campaign orchestration,
payment success/failure/refund authorization, and Eureka load-balancer
selection. The API Gateway also has an HTTP integration test for its status
and browser-facing discovery endpoints. Test reports are written under each
module's `target/surefire-reports` directory.

The gateway root returns a small JSON status document; API requests use the
documented `/api/...` routes. Eureka is a separate application in
`eureka-server` and its registry dashboard is at http://localhost:8761. There
is no separate Eureka "load balancer" page: Eureka discovers service instances,
and Spring Cloud LoadBalancer routes requests to them.

### Load balancing

Eureka is the service registry; the dashboard above displays registrations.
The API Gateway and the OpenFeign clients use Spring Cloud LoadBalancer's
round-robin selection for services registered in Eureka. Gateway routes use
`lb://AUTH-SERVICE`, `lb://CAMPAIGN-SERVICE`, `lb://CONTRIBUTION-SERVICE`, and
`lb://PAYMENT-SERVICE`; Feign clients use the registered campaign and payment
service names. Start more than one instance of a service on distinct ports to
enable balancing across those instances.

The gateway also exposes demo endpoints for the frontend load-balancer
visualizer: `GET /api/load-balancer/services` lists Eureka instances and
`GET /api/load-balancer/select?service=CAMPAIGN-SERVICE` shows the instance
chosen by Spring Cloud LoadBalancer. These demo endpoints are available after
the updated API Gateway is rebuilt and restarted.

For example, after starting the regular API Gateway on port 8080, run a second
gateway from a separate PowerShell terminal:

```powershell
Set-Location .\api-gateway
# Set JWT_SECRET to the same value used by the other services before starting.
$env:SERVER_PORT = "8085"
mvn spring-boot:run
```

Both gateway instances register with Eureka. To distribute browser requests
between them, configure the frontend with
`VITE_API_BASE_URLS=http://localhost:8080,http://localhost:8085` and restart
Vite. The frontend and gateway load balancers are separate: the frontend
balances across gateway URLs, and each gateway balances across backend service
instances discovered through Eureka.

To see backend service balancing as well, run a second instance of a service
under its existing Eureka service name. For example, from another terminal,
start a second Auth Service on a free port, using the same database settings
and `JWT_SECRET` as the first instance:

```powershell
Set-Location .\auth-service
$env:SERVER_PORT = "8086"
mvn spring-boot:run
```

Once `AUTH-SERVICE` shows both instances in Eureka, requests to
`/api/auth/**` are distributed between them by the gateway.

### 2. Frontend

The existing React/Vite frontend already has an API adapter for
`base44.entities.*` and `base44.auth.*`; keep that adapter in place to retain
frontend gateway load balancing.

Set:

```env
VITE_API_BASE_URL=http://localhost:8080
# Optional when running multiple gateways:
VITE_API_BASE_URLS=http://localhost:8080,http://localhost:8085
```

The adapter keeps the existing frontend calling style while routing requests to the Spring microservices.

### 3. Demo flow

Register:
POST /api/auth/register

Login:
POST /api/auth/login

Create campaign with CREATOR JWT:
POST /api/campaigns

Contribute with BACKER JWT:
POST /api/contributions

The Contribution Service:
1. validates the campaign
2. calls Payment Service
3. creates the contribution
4. calls Campaign Service to update the aggregate
5. Campaign Service broadcasts a WebSocket event

The campaign details page can therefore update without refresh.

## Demo payment

Payments are intentionally mocked. No real money is moved.

Supported demo methods:
- UPI
- CARD
- NET_BANKING
- WALLET

Any normal positive amount succeeds unless the request explicitly sends:
`"forceFailure": true`

## WebSocket

Connect to:

`ws://localhost:8080/ws`

Subscribe to:

`/topic/campaign/{campaignId}`

Example event:

```json
{
  "type": "CONTRIBUTION_SUCCESS",
  "campaignId": 1,
  "contributionId": 12,
  "amount": 500,
  "currentAmount": 15500,
  "backersCount": 21,
  "backerName": "Demo User"
}
```

## Important

The uploaded frontend snippets show the existing UI is tightly coupled to the Base44 SDK. The adapter in this package preserves those calls so you do not need to rewrite every page. The supplied snippets use Campaign and Contribution list/get/filter/subscribe plus authentication, which are covered by the adapter.

For production, add an external payment provider, HTTPS, secret management, refresh-token rotation, rate limiting, persistent message broker, audit logging, and centralized observability.
