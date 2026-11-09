import { describe, expect, it } from "vitest";
import app from "../src/index.js";

// Minimal in-memory HTTP caller for Express app without needing supertest
async function request(path: string, options: { method?: string; body?: any } = {}) {
  const server = app.listen(0);
  const address = server.address() as any;
  const url = `http://127.0.0.1:${address.port}${path}`;

  try {
    const res = await fetch(url, {
      method: options.method || "GET",
      headers: { "Content-Type": "application/json" },
      body: options.body ? JSON.stringify(options.body) : undefined,
    });
    const json = await res.json();
    return { status: res.status, body: json };
  } finally {
    server.close();
  }
}

describe("Trading Service REST API", () => {
  it("GET / returns root probe", async () => {
    const res = await request("/");
    expect(res.status).toBe(200);
    expect(res.body.name).toBe("ASTRA Solana Trading Service");
  });

  it("GET /api/v1/health returns health status", async () => {
    const res = await request("/api/v1/health");
    expect(res.status).toBe(200);
    expect(res.body.service).toBe("astra-trading-service");
    expect(res.body.walletPublicKey).toBeDefined();
  });

  it("POST /api/v1/risk/kill-switch engages and disengages emergency stop", async () => {
    const engageRes = await request("/api/v1/risk/kill-switch", {
      method: "POST",
      body: { active: true },
    });
    expect(engageRes.status).toBe(200);
    expect(engageRes.body.killSwitchActive).toBe(true);
    expect(engageRes.body.walletRevoked).toBe(true);

    const disengageRes = await request("/api/v1/risk/kill-switch", {
      method: "POST",
      body: { active: false },
    });
    expect(disengageRes.status).toBe(200);
    expect(disengageRes.body.killSwitchActive).toBe(false);
    expect(disengageRes.body.walletRevoked).toBe(false);
  });

  it("POST /api/v1/swap/quote rejects amounts exceeding per-trade cap", async () => {
    const res = await request("/api/v1/swap/quote", {
      method: "POST",
      body: {
        inputMint: "So11111111111111111111111111111111111111112",
        outputMint: "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
        amount: "5000000000", // 5.0 SOL (cap is 1.0 SOL)
      },
    });

    expect(res.status).toBe(403);
    expect(res.body.error).toBe("SWAP_BLOCKED_BY_RISK_POLICY");
    expect(res.body.violations[0]).toContain("PER_TRADE_CAP_EXCEEDED");
  });
});

