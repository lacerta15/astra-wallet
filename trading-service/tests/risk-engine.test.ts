import { beforeEach, describe, expect, it } from "vitest";
import { RiskEngine } from "../src/risk/risk-engine.js";

describe("RiskEngine", () => {
  let risk: RiskEngine;

  beforeEach(() => {
    risk = new RiskEngine();
    risk.reset();
  });

  it("should permit safe swap below limits", () => {
    const result = risk.validateSwap({
      inputMint: "So11111111111111111111111111111111111111112",
      outputMint: "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
      amountSol: 0.25,
      slippageBps: 50,
      idempotencyKey: "test_tx_01",
    });

    expect(result.allowed).toBe(true);
    expect(result.violations).toHaveLength(0);
  });

  it("should reject swap exceeding per-trade cap", () => {
    const result = risk.validateSwap({
      inputMint: "So11111111111111111111111111111111111111112",
      outputMint: "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
      amountSol: 2.5, // limit is 1.0
      slippageBps: 50,
    });

    expect(result.allowed).toBe(false);
    expect(result.violations[0]).toContain("PER_TRADE_CAP_EXCEEDED");
  });

  it("should reject swap with excessive slippage", () => {
    const result = risk.validateSwap({
      inputMint: "So11111111111111111111111111111111111111112",
      outputMint: "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
      amountSol: 0.1,
      slippageBps: 500, // limit is 300
    });

    expect(result.allowed).toBe(false);
    expect(result.violations[0]).toContain("SLIPPAGE_TOO_HIGH");
  });

  it("should block all operations when Emergency Kill Switch is engaged", () => {
    risk.setKillSwitch(true);
    expect(risk.getKillSwitch()).toBe(true);

    const result = risk.validateSwap({
      inputMint: "So11111111111111111111111111111111111111112",
      outputMint: "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
      amountSol: 0.05,
      slippageBps: 20,
    });

    expect(result.allowed).toBe(false);
    expect(result.violations[0]).toContain("KILL_SWITCH_ACTIVE");
  });

  it("should prevent duplicate order execution via idempotency key", () => {
    const key = "unique_swap_order_001";
    risk.recordTradeExecution(0.5, key);

    const result = risk.validateSwap({
      inputMint: "So11111111111111111111111111111111111111112",
      outputMint: "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
      amountSol: 0.1,
      slippageBps: 50,
      idempotencyKey: key,
    });

    expect(result.allowed).toBe(false);
    expect(result.violations[0]).toContain("DUPLICATE_ORDER");
  });

  it("should warn and require approval if token has active mint or freeze authorities", () => {
    const result = risk.validateSwap({
      inputMint: "So11111111111111111111111111111111111111112",
      outputMint: "MemeCoin11111111111111111111111111111111111",
      amountSol: 0.1,
      slippageBps: 50,
      isTokenMintable: true,
      isTokenFreezable: true,
    });

    expect(result.allowed).toBe(true);
    expect(result.requiresApproval).toBe(true);
    expect(result.warnings).toContain("TOKEN_MINTABLE: Mint authority is not revoked. Supply can be inflated by the creator.");
    expect(result.warnings).toContain("TOKEN_FREEZABLE: Freeze authority is active. Accounts can be frozen by the creator.");
  });
});

