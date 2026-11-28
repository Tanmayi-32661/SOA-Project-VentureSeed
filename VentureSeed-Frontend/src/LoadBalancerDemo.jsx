import React, { useEffect, useState } from "react";
import { Activity, ArrowLeftRight, CheckCircle2, CircleHelp, RefreshCw, Server, ShieldCheck, Waypoints } from "lucide-react";
import { getNextApiGatewayUrls } from "./api/gatewayPool";

async function getFromGateway(path) {
  const gateways = getNextApiGatewayUrls({ failover: true });
  let lastError;

  for (const gateway of gateways) {
    try {
      const response = await fetch(`${gateway}${path}`);
      const data = await response.json().catch(() => ({}));
      if (!response.ok) {
        if (response.status === 404) {
          throw new Error("Restart the API Gateway from the updated backend source, then refresh this demo.");
        }
        throw new Error(data.detail || data.message || `Request failed (${response.status})`);
      }
      return data;
    } catch (error) {
      if (error instanceof TypeError) {
        lastError = error;
        continue;
      }
      throw error;
    }
  }

  if (lastError) {
    throw new Error(
      "Could not reach a configured API Gateway. Ensure the updated gateway is running and allows frontend CORS."
    );
  }
  throw new Error("No API gateway responded.");
}

function instanceAddress(instance) {
  return `${instance.host}:${instance.port}`;
}

export default function LoadBalancerDemo() {
  const [services, setServices] = useState([]);
  const [selectedService, setSelectedService] = useState("CAMPAIGN-SERVICE");
  const [history, setHistory] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const registeredCount = services.find(service => service.name === selectedService)?.instances.length ?? 0;

  useEffect(() => {
    let active = true;

    async function refreshServices() {
      try {
        const snapshot = await getFromGateway("/api/load-balancer/services");
        if (active) {
          setServices(snapshot.services);
          setError("");
        }
      } catch (requestError) {
        if (active) setError(requestError.message);
      }
    }

    refreshServices();
    const timer = window.setInterval(refreshServices, 5000);
    return () => {
      active = false;
      window.clearInterval(timer);
    };
  }, []);

  async function sendRequest() {
    setLoading(true);
    setError("");
    try {
      const result = await getFromGateway(
        `/api/load-balancer/select?service=${encodeURIComponent(selectedService)}`
      );
      setHistory(current => [
        { ...result, id: `${result.requestNumber}-${Date.now()}` },
        ...current
      ].slice(0, 8));
      const snapshot = await getFromGateway("/api/load-balancer/services");
      setServices(snapshot.services);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="lb-page">
      <header className="lb-heading">
        <span className="lb-eyebrow"><Activity size={15}/> LIVE SYSTEM DEMO</span>
        <h1>Service Load Balancer</h1>
        <p>Watch Eureka discovery and Spring Cloud LoadBalancer route requests to healthy service instances.</p>
        <a className="lb-registry-link" href="http://localhost:8761/" target="_blank" rel="noreferrer">
          <Waypoints size={17}/> Open Eureka service registry <span aria-hidden="true">↗</span>
        </a>
      </header>

      <section className="lb-flow" aria-label="How load balancing works">
        <div className="lb-flow-card"><span className="lb-flow-icon"><Activity/></span><small>STEP 1</small><strong>Incoming request</strong><span>API Gateway</span></div>
        <ArrowLeftRight className="lb-flow-arrow"/>
        <div className="lb-flow-card lb-flow-highlight"><span className="lb-flow-icon"><Waypoints/></span><small>STEP 2</small><strong>Round robin</strong><span>Spring Cloud LoadBalancer</span></div>
        <ArrowLeftRight className="lb-flow-arrow"/>
        <div className="lb-flow-card"><span className="lb-flow-icon"><Server/></span><small>STEP 3</small><strong>Healthy instance</strong><span>Discovered through Eureka</span></div>
      </section>

      <section className="lb-panel">
        <div className="lb-panel-heading">
          <div><span className="lb-eyebrow">LIVE FROM EUREKA</span><h2>Registered service instances</h2></div>
          <span className="lb-live"><i/> Refreshes every 5 seconds</span>
        </div>
        {error && <p className="lb-error" role="alert">{error}</p>}
        <div className="lb-services">
          {services.map(service => (
            <button
              type="button"
              className={`lb-service ${selectedService === service.name ? "selected" : ""}`}
              key={service.name}
              onClick={() => setSelectedService(service.name)}
            >
              <span className="lb-service-name">{service.name.replace("-SERVICE", "")}</span>
              <span className="lb-count">{service.instances.length} {service.instances.length === 1 ? "instance" : "instances"}</span>
              <span className={`lb-status ${service.instances.length ? "" : "down"}`}>
                <i/>{service.instances.length ? "UP" : "NO INSTANCES"}
              </span>
              {service.instances.length > 0 && (
                <span className="lb-instance-list">
                  {service.instances.map(instance => (
                    <span className="lb-instance" key={instance.instanceId}>
                      <CheckCircle2 size={14}/>{instanceAddress(instance)}
                    </span>
                  ))}
                </span>
              )}
            </button>
          ))}
          {!services.length && !error && <p className="lb-loading">Connecting to Eureka through the API Gateway…</p>}
        </div>
        {registeredCount < 2 && services.length > 0 && (
          <p className="lb-note"><CircleHelp size={17}/> Start another {selectedService.replace("-SERVICE", "")} instance to see requests rotate between replicas.</p>
        )}
      </section>

      <section className="lb-panel lb-demo-panel">
        <div className="lb-panel-heading">
          <div><span className="lb-eyebrow">TRY IT LIVE</span><h2>Send a test request</h2></div>
          <span className="lb-request-count"><Activity size={16}/> {history.length} demo requests</span>
        </div>
        <div className="lb-controls">
          <label htmlFor="lb-service">Service to balance</label>
          <select id="lb-service" value={selectedService} onChange={event => setSelectedService(event.target.value)}>
            {services.map(service => <option value={service.name} key={service.name}>{service.name}</option>)}
          </select>
          <button className="btn" type="button" onClick={sendRequest} disabled={loading || !registeredCount}>
            {loading ? <RefreshCw className="lb-spin" size={17}/> : <ArrowLeftRight size={17}/>}
            {loading ? "Selecting instance…" : "Send request"}
          </button>
        </div>
        <div className="lb-history" aria-live="polite">
          {history.map((item, index) => (
            <div className={`lb-history-row ${index === 0 ? "latest" : ""}`} key={item.id}>
              <span className="lb-history-number">#{item.requestNumber}</span>
              <span className="lb-history-service">{item.service}</span>
              <ArrowLeftRight size={15}/>
              <span className="lb-history-instance"><Server size={15}/>{instanceAddress(item.selectedInstance)}</span>
              <span className="lb-history-health"><i/> healthy</span>
            </div>
          ))}
          {!history.length && <p className="lb-empty">Choose a registered service, then send requests to see which instance Eureka's load balancer selects.</p>}
        </div>
      </section>

      {registeredCount < 2 && (
        <details className="lb-replica-help">
          <summary>How to show requests balancing across two instances</summary>
          <ol>
            <li>In your IDE, duplicate the Auth Service run configuration.</li>
            <li>Set the second instance port to <code>8086</code>.</li>
            <li>Keep the same Eureka URL, database settings, and JWT secret as the first instance.</li>
            <li>Run both instances, wait for both to appear in Eureka, then send several requests here.</li>
          </ol>
          <p>Use a second gateway on port <code>8085</code> only if you also want to demonstrate frontend gateway balancing. Both gateway instances must use the same JWT secret.</p>
        </details>
      )}

      <p className="lb-footnote"><ShieldCheck size={16}/> The demo uses the gateway's Eureka registry and Spring Cloud LoadBalancer. API traffic is routed through <code>lb://SERVICE-NAME</code>.</p>
    </main>
  );
}
