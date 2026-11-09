import { describe, expect, it } from "vitest";
import { SmartMoneyTracker } from "../src/smart-money/smart-money-tracker.js";

describe("Smart Money Tracker Engine", () => {
  it("initializes with default smart money wallets", () => {
    const tracker = new SmartMoneyTracker();
    const wallets = tracker.listTrackedWallets();

    expect(wallets.length).toBeGreaterThanOrEqual(3);
    const alphaSniper = wallets.find((w) => w.label === "Alpha Sniper #1");
    expect(alphaSniper).toBeDefined();
    expect(alphaSniper?.tier).toBe("SNIPER");
    expect(alphaSniper?.winRate).toBe(78.4);
  });

  it("adds and removes tracked wallets dynamically", () => {
    const tracker = new SmartMoneyTracker();
    const newWallet = {
      address: "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
      label: "BONK Team Deployer",
      tier: "WHALE" as const,
      winRate: 92.5,
      totalPnlSol: 3400.0,
      active: true,
    };

    const added = tracker.trackWallet(newWallet);
    expect(added.address).toBe(newWallet.address);
    expect(added.addedAtMs).toBeGreaterThan(0);

    const lookup = tracker.getTrackedWallet(newWallet.address);
    expect(lookup?.label).toBe("BONK Team Deployer");

    const removed = tracker.untrackWallet(newWallet.address);
    expect(removed).toBe(true);
    expect(tracker.getTrackedWallet(newWallet.address)).toBeUndefined();
  });

  it("records trade events and filters activity by wallet", () => {
    const tracker = new SmartMoneyTracker();
    const customWallet = "4vW2Lp8xYz...test1";

    tracker.recordTradeEvent({
      signature: "sig_custom_1",
      walletAddress: customWallet,
      walletLabel: "Test Wallet",
      type: "BUY",
      tokenMint: "DezX...bonk",
      tokenSymbol: "BONK",
      amountSol: 5.0,
      tokenAmount: 140000,
      priceUsd: 0.000034,
      timestampMs: Date.now(),
    });

    const allActivity = tracker.getActivity();
    expect(allActivity.some((a) => a.signature === "sig_custom_1")).toBe(true);

    const filtered = tracker.getActivity(customWallet);
    expect(filtered.length).toBe(1);
    expect(filtered[0].signature).toBe("sig_custom_1");
    expect(filtered[0].amountSol).toBe(5.0);
  });
});

