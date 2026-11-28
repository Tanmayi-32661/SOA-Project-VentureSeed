import { Client } from "@stomp/stompjs";
import { getNextApiGatewayUrl } from "./api/gatewayPool";

export function subscribeToCampaign(campaignId, onMessage) {
  const client = new Client({
    webSocketFactory: () =>
      new WebSocket(getNextApiGatewayUrl().replace(/^http/, "ws") + "/ws"),
    reconnectDelay: 3000,
    onConnect: () => {
      client.subscribe(`/topic/campaign/${campaignId}`, frame => {
        try { onMessage(JSON.parse(frame.body)); } catch {}
      });
    }
  });
  client.activate();
  return () => client.deactivate();
}
