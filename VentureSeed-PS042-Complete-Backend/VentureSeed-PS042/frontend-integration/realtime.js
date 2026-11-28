import { Client } from "@stomp/stompjs";

const API = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

export function subscribeToCampaign(campaignId, onMessage) {
  const wsUrl = API.replace(/^http/, "ws") + "/ws";
  const client = new Client({
    brokerURL: wsUrl,
    reconnectDelay: 3000,
    onConnect: () => {
      client.subscribe(`/topic/campaign/${campaignId}`, frame => {
        onMessage(JSON.parse(frame.body));
      });
    }
  });
  client.activate();
  return () => client.deactivate();
}
