# VentureSeed Frontend

This is a standalone React + Vite frontend wired to the Spring Boot microservices backend.

## Start

1. Start the backend services from the backend ZIP.
2. Copy `.env.example` to `.env`.
3. Configure the API Gateway address:
   VITE_API_BASE_URL=http://localhost:8080
4. Run:

npm install
npm run dev

Open the Vite URL shown by the terminal.

## Docker

The `Dockerfile` builds the Vite app and serves it with Nginx on port `10000`.
Set the `VITE_API_BASE_URL` Docker build argument to the public HTTPS URL of
the deployed API Gateway; Vite embeds this value in the frontend at build time.
The Nginx configuration falls back to `index.html` for client-side routes.
The repository-root `render.yaml` configures this build argument from the
deployed gateway URL when deploying through Render Blueprints.

## Load balancing

The browser distributes API requests round-robin across the configured API
Gateway instances. Set `VITE_API_BASE_URLS` in `.env` to a comma-separated list,
for example:

```env
VITE_API_BASE_URLS=http://localhost:8080,http://localhost:8085
```

This setting takes precedence over `VITE_API_BASE_URL`. Safe read requests
(`GET`, `HEAD`, and `OPTIONS`) try the other gateways if a connection fails;
write requests are not retried to avoid duplicating actions. Configure only
gateway instances that are intended to receive browser traffic, and restart
Vite after changing `.env`.

The backend gateway uses Eureka service discovery and Spring Cloud LoadBalancer
to distribute requests to registered service instances. Eureka's registry
dashboard is at [http://localhost:8761](http://localhost:8761); the dashboard
shows registered services but does not itself handle request traffic.

Open `/load-balancer` in the frontend for the live Eureka instance list and
interactive Spring Cloud LoadBalancer demo. The gateway must be restarted from
the updated source for its `/api/load-balancer/**` demo endpoints to be
available. Register two or more instances of a service to show requests
rotating between replicas.

## Main routes

/
 /explore
 /campaign/:id
 /login
 /register
 /create
 /about
 /how-it-works

## Real-time

Campaign details uses STOMP/WebSocket and subscribes to:

/topic/campaign/{campaignId}

The backend broadcasts successful contribution events from Campaign Service.

## Important

This frontend is a complete runnable replacement/demo based on the supplied VentureSeed page code and the backend API contract. It does not claim to reproduce unavailable Base44-only components that were not supplied, such as the original shadcn component tree, dashboard pages, ContributionFlow implementation, AuthContext implementation, or all original styling assets.
