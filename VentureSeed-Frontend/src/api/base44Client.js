import { getNextApiGatewayUrls } from "./gatewayPool";

const TOKEN = "ventureseed_access_token";
const USER = "ventureseed_user";

function token() { return localStorage.getItem(TOKEN); }
function setToken(v) { v ? localStorage.setItem(TOKEN, v) : localStorage.removeItem(TOKEN); }

async function request(path, options = {}) {
  const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  if (token()) headers.Authorization = `Bearer ${token()}`;
  const method = (options.method || "GET").toUpperCase();
  const failover = ["GET", "HEAD", "OPTIONS"].includes(method);
  const gateways = getNextApiGatewayUrls({ failover });
  let response;
  for (let index = 0; index < gateways.length; index += 1) {
    try {
      response = await fetch(gateways[index] + path, { ...options, headers });
      break;
    } catch (error) {
      if (!failover || index === gateways.length - 1) throw error;
    }
  }
  if (!response) throw new Error("No API gateway responded.");
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try { const data = await response.json(); message = data.message || data.detail || data.error || data.title || message; } catch {}
    const error = new Error(message);
    error.status = response.status;
    throw error;
  }
  if (response.status === 204) return null;
  return response.json();
}

const campaignMap = c => ({
  ...c,
  created_date: c.createdDate,
  currentAmount: c.currentAmount,
  targetAmount: c.targetAmount,
  backersCount: c.backersCount,
  startDate: c.startDate,
  endDate: c.endDate,
  minimumContribution: c.minimumContribution
});

const contributionMap = c => ({
  ...c,
  created_date: c.createdDate,
  campaignId: c.campaignId,
  backerName: c.backerName,
  paymentMethod: c.paymentMethod
});

export const base44 = {
  entities: {
    Campaign: {
      async list(sort = "-created_date", limit = 100) {
        const sortBy = sort === "-currentAmount" ? "funded" : "created";
        const data = await request(`/api/campaigns?sort=${sortBy}`);
        return data.slice(0, limit).map(campaignMap);
      },
      async get(id) { return campaignMap(await request(`/api/campaigns/${id}`)); },
      async create(data) {
        return campaignMap(await request("/api/campaigns", {
          method: "POST", body: JSON.stringify(data)
        }));
      },
      async update(id, data) {
        return campaignMap(await request(`/api/campaigns/${id}`, {
          method: "PUT", body: JSON.stringify(data)
        }));
      },
      async launch(id) {
        return campaignMap(await request(`/api/campaigns/${id}/launch`, {
          method: "POST"
        }));
      }
    },
    Contribution: {
      async filter(filters = {}, sort = "-created_date", limit = 20) {
        let data = [];
        if (filters.campaignId != null)
          data = await request(`/api/contributions/campaign/${filters.campaignId}`);
        else if (filters.userId != null)
          data = await request(`/api/contributions/user/${filters.userId}`);
        return data.slice(0, limit).map(contributionMap);
      },
      async create(data) {
        return contributionMap(await request("/api/contributions", {
          method: "POST", body: JSON.stringify(data)
        }));
      }
    }
  },
  auth: {
    async register(data) {
      return request("/api/auth/register", {
        method: "POST",
        body: JSON.stringify({
          email: data.email,
          password: data.password,
          fullName: data.fullName || data.full_name || "",
          phone: data.phone || "",
          role: data.role || data.account_type || "BACKER"
        })
      });
    },
    async loginViaEmailPassword(email, password) {
      const data = await request("/api/auth/login", {
        method: "POST", body: JSON.stringify({ email, password })
      });
      setToken(data.access_token);
      localStorage.setItem(USER, JSON.stringify(data.user));
      return data;
    },
    async me() {
      return request("/api/auth/me");
    },
    setToken,
    logout() {
      setToken(null);
      localStorage.removeItem(USER);
    },
    isAuthenticated() { return !!token(); }
  }
};

export function currentUser() {
  try { return JSON.parse(localStorage.getItem(USER) || "null"); }
  catch { return null; }
}

export default base44;
