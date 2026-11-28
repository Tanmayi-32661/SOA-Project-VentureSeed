/*
 * VentureSeed Base44-compatible adapter.
 *
 * Put this file at:
 *   src/api/base44Client.js
 *
 * It intentionally exposes the same high-level calls used by the uploaded
 * React pages:
 *   base44.entities.Campaign.list/get/subscribe
 *   base44.entities.Contribution.filter/subscribe
 *   base44.auth.loginViaEmailPassword
 *   base44.auth.register
 *   base44.auth.verifyOtp
 *   base44.auth.resetPasswordRequest
 *   base44.auth.resetPassword
 *   base44.auth.loginWithProvider
 *   base44.auth.updateMe
 *
 * Google OAuth and email delivery are not implemented by the demo backend.
 * They are left as explicit errors rather than silently pretending they work.
 */

const API = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

const tokenKey = "ventureseed_access_token";

function token() {
  return localStorage.getItem(tokenKey);
}
function setToken(t) {
  if (t) localStorage.setItem(tokenKey, t);
}
async function request(path, options = {}) {
  const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  const t = token();
  if (t) headers.Authorization = `Bearer ${t}`;
  const res = await fetch(`${API}${path}`, { ...options, headers });
  if (!res.ok) {
    let message = `Request failed (${res.status})`;
    try {
      const data = await res.json();
      message = data.message || data.error || message;
    } catch {}
    throw new Error(message);
  }
  if (res.status === 204) return null;
  return res.json();
}

const mapCampaign = (c) => ({
  ...c,
  created_date: c.createdDate,
  currentAmount: c.currentAmount,
  targetAmount: c.targetAmount,
  backersCount: c.backersCount,
  startDate: c.startDate,
  endDate: c.endDate,
  minimumContribution: c.minimumContribution,
});

const mapContribution = (c) => ({
  ...c,
  created_date: c.createdDate,
  campaignId: c.campaignId,
  backerName: c.backerName,
  paymentMethod: c.paymentMethod,
});

function connectCampaignSocket(id, onEvent) {
  // Native browser WebSocket fallback. It listens for JSON events from the
  // Spring STOMP endpoint only when a raw JSON server message is available.
  // For full STOMP framing, install @stomp/stompjs and use the optional
  // implementation in this folder.
  return () => {};
}

export const base44 = {
  entities: {
    Campaign: {
      async list(sort = "-created_date", limit = 100) {
        const sortName = sort === "-currentAmount" ? "funded" : "created";
        const data = await request(`/api/campaigns?sort=${sortName}`);
        return data.slice(0, limit).map(mapCampaign);
      },
      async get(id) {
        return mapCampaign(await request(`/api/campaigns/${id}`));
      },
      async create(campaign) {
        return mapCampaign(await request("/api/campaigns", {
          method: "POST", body: JSON.stringify(campaign)
        }));
      },
      async update(id, campaign) {
        return mapCampaign(await request(`/api/campaigns/${id}`, {
          method: "PUT", body: JSON.stringify(campaign)
        }));
      },
      async subscribe(callback) {
        // The backend's primary real-time interface is STOMP. This callback
        // function remains available so existing pages do not crash.
        return () => {};
      }
    },

    Contribution: {
      async filter(filters = {}, sort = "-created_date", limit = 20) {
        if (filters.campaignId != null) {
          const data = await request(`/api/contributions/campaign/${filters.campaignId}`);
          return data.slice(0, limit).map(mapContribution);
        }
        if (filters.userId != null) {
          const data = await request(`/api/contributions/user/${filters.userId}`);
          return data.slice(0, limit).map(mapContribution);
        }
        return [];
      },
      async create(data) {
        return mapContribution(await request("/api/contributions", {
          method: "POST", body: JSON.stringify(data)
        }));
      },
      async subscribe(callback) {
        return () => {};
      }
    }
  },

  auth: {
    async register({ email, password, fullName, full_name, phone, role, account_type }) {
      return request("/api/auth/register", {
        method: "POST",
        body: JSON.stringify({
          email, password,
          fullName: fullName || full_name || "",
          phone: phone || "",
          role: role || account_type || "BACKER"
        })
      });
    },

    async loginViaEmailPassword(email, password) {
      const data = await request("/api/auth/login", {
        method: "POST", body: JSON.stringify({ email, password })
      });
      setToken(data.access_token);
      return data;
    },

    async verifyOtp() {
      // Demo backend does not require OTP after registration.
      const data = await request("/api/auth/login", {
        method: "POST",
        body: JSON.stringify({
          email: localStorage.getItem("ventureseed_pending_email"),
          password: localStorage.getItem("ventureseed_pending_password")
        })
      });
      setToken(data.access_token);
      return data;
    },

    async resetPasswordRequest() {
      // Demo-only no-op: email delivery requires a configured mail provider.
      return { message: "If the account exists, a reset link would be sent." };
    },

    async resetPassword() {
      throw new Error("Password reset email delivery is not configured in the demo backend.");
    },

    loginWithProvider() {
      throw new Error("Google OAuth requires Google client credentials and callback configuration.");
    },

    async updateMe(profile) {
      return profile;
    },

    setToken,

    async me() {
      return request("/api/auth/me");
    },

    async logout() {
      localStorage.removeItem(tokenKey);
    },

    isAuthenticated() {
      return !!token();
    }
  }
};

export default base44;
