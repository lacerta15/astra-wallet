import { describe, it, expect, beforeEach } from "vitest";
import {
  Keypair,
  LAMPORTS_PER_SOL,
  PublicKey,
  SystemProgram,
  TransactionMessage,
  VersionedTransaction,
} from "@solana/web3.js";
import app from "../src/index.js";
import { surfpoolFork } from "../src/testing/surfpool-fork-simulator.js";
import { transactionSimulator } from "../src/execution/transaction-simulator.js";

// In-memory HTTP caller for Express routes
async function apiRequest(path: string, options: { method?: string; body?: any } = {}) {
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

describe("Surfpool Solana Mainnet Forking & Simulation Suite", () => {
  beforeEach(() => {
    surfpoolFork.clearCache();
  });

  it("should fork and resolve live mainnet token mints just-in-time", async () => {
    const wsolMint = "So11111111111111111111111111111111111111112";
    const usdcMint = "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v";

    const wsolAccount = await surfpoolFork.getOrFetchAccount(wsolMint);
    const usdcAccount = await surfpoolFork.getOrFetchAccount(usdcMint);

    expect(wsolAccount).not.toBeNull();
    expect(wsolAccount?.pubkey).toBe(wsolMint);
    expect(wsolAccount?.owner).toBe("TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA");

    expect(usdcAccount).not.toBeNull();
    expect(usdcAccount?.pubkey).toBe(usdcMint);
  });

  it("should execute Surfpool time travel cheatcode to advance slots and clock", () => {
    const initialSlot = surfpoolFork.getCurrentSlot();
    const slotsToAdvance = 1_500;

    const result = surfpoolFork.timeTravel(slotsToAdvance);

    expect(result.oldSlot).toBe(initialSlot);
    expect(result.newSlot).toBe(initialSlot + slotsToAdvance);
    expect(result.advancedSeconds).toBe(Math.round(slotsToAdvance * 0.4));
  });

  it("should simulate a valid VersionedTransaction against forked mainnet state", async () => {
    const payer = Keypair.generate();
    const recipient = Keypair.generate();

    // Create a real VersionedTransaction
    const instructions = [
      SystemProgram.transfer({
        fromPubkey: payer.publicKey,
        toPubkey: recipient.publicKey,
        lamports: 100_000,
      }),
    ];

    const messageV0 = new TransactionMessage({
      payerKey: payer.publicKey,
      recentBlockhash: "11111111111111111111111111111111",
      instructions,
    }).compileToV0Message();

    const transaction = new VersionedTransaction(messageV0);
    transaction.sign([payer]);

    const txBase64 = Buffer.from(transaction.serialize()).toString("base64");

    // Simulate in Surfpool runtime
    const trace = await surfpoolFork.simulateForkedTransaction(txBase64);

    expect(trace.success).toBe(true);
    expect(trace.unitsConsumed).toBeGreaterThan(0);
    expect(trace.logs.length).toBeGreaterThan(0);
    expect(trace.logs[0]).toContain("[Surfpool Fork]");
    expect(trace.accountDiffs.length).toBeGreaterThanOrEqual(1);
  });

  it("should integrate with ASTRA TransactionSimulator and report CU & execution logs", async () => {
    const payer = Keypair.generate();
    const recipient = Keypair.generate();

    const instructions = [
      SystemProgram.transfer({
        fromPubkey: payer.publicKey,
        toPubkey: recipient.publicKey,
        lamports: 50_000,
      }),
    ];

    const messageV0 = new TransactionMessage({
      payerKey: payer.publicKey,
      recentBlockhash: "4uQeVj5tqViQh7yWWGStvkEG1Zmhx6uasJtWCJziofM",
      instructions,
    }).compileToV0Message();

    const transaction = new VersionedTransaction(messageV0);
    transaction.sign([payer]);
    const txBase64 = Buffer.from(transaction.serialize()).toString("base64");

    // Test ASTRA's transaction simulator
    const simResult = await transactionSimulator.simulate(txBase64);

    expect(simResult).toBeDefined();
    expect(typeof simResult.success).toBe("boolean");
    expect(Array.isArray(simResult.logs)).toBe(true);
  });

  it("should test POST /api/v1/simulate route with realistic transaction payload", async () => {
    const payer = Keypair.generate();
    const instructions = [
      SystemProgram.transfer({
        fromPubkey: payer.publicKey,
        toPubkey: Keypair.generate().publicKey,
        lamports: 10_000,
      }),
    ];

    const messageV0 = new TransactionMessage({
      payerKey: payer.publicKey,
      recentBlockhash: "11111111111111111111111111111111",
      instructions,
    }).compileToV0Message();

    const transaction = new VersionedTransaction(messageV0);
    transaction.sign([payer]);
    const txBase64 = Buffer.from(transaction.serialize()).toString("base64");

    const res = await apiRequest("/api/v1/simulate", {
      method: "POST",
      body: { transactionBase64: txBase64 },
    });

    expect(res.status).toBe(200);
    expect(res.body).toHaveProperty("success");
    expect(res.body).toHaveProperty("unitsConsumed");
    expect(res.body).toHaveProperty("logs");
  });

  it("should reject invalid / corrupted base64 payloads on POST /api/v1/simulate", async () => {
    const res = await apiRequest("/api/v1/simulate", {
      method: "POST",
      body: { transactionBase64: "not_a_valid_base64_solana_transaction" },
    });

    expect(res.status).toBe(200);
    // Simulation fails gracefully rather than crashing the server
    expect(res.body.success).toBe(false);
    expect(res.body.error).toBeDefined();
  });
});
