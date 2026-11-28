const env = import.meta.env || {};
const configuredGateways =
  env.VITE_API_BASE_URLS ||
  env.VITE_API_BASE_URL ||
  "http://localhost:8080";

const gateways = [...new Set(
  configuredGateways
    .split(",")
    .map(url => url.trim().replace(/\/+$/, ""))
    .filter(Boolean)
)];

if (!gateways.length) {
  throw new Error("Configure at least one URL in VITE_API_BASE_URLS.");
}

let nextGateway = 0;

export function getNextApiGatewayUrls({ failover = false } = {}) {
  const start = nextGateway;
  nextGateway = (nextGateway + 1) % gateways.length;

  const count = failover ? gateways.length : 1;
  return Array.from(
    { length: count },
    (_, offset) => gateways[(start + offset) % gateways.length]
  );
}

export function getNextApiGatewayUrl() {
  return getNextApiGatewayUrls()[0];
}
