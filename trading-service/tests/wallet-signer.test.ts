import { Keypair } from "@solana/web3.js";
import bs58 from "bs58";
import { describe, expect, it } from "vitest";
import { TradingKeypairSigner } from "../src/wallet/keypair-signer.js";

describe("TradingKeypairSigner", () => {
  it("should generate a valid Solana keypair if no secret provided", () => {
    const signer = new TradingKeypairSigner();
    expect(signer.publicKey).toBeDefined();
    expect(signer.publicKey.length).toBeGreaterThanOrEqual(32);
    expect(signer.isRevoked).toBe(false);
  });

  it("should initialize from a base58 secret key", () => {
    const kp = Keypair.generate();
    const b58 = bs58.encode(kp.secretKey);

    const signer = new TradingKeypairSigner(b58);
    expect(signer.publicKey).toBe(kp.publicKey.toBase58());
  });

  it("should prevent signing when revoked", async () => {
    const signer = new TradingKeypairSigner();
    signer.revoke();
    expect(signer.isRevoked).toBe(true);

    await expect(signer.signTransaction("dummyBase64")).rejects.toThrow("WALLET_REVOKED");

    signer.unrevoke();
    expect(signer.isRevoked).toBe(false);
  });

  it("should reject malformed or invalid transaction payloads", async () => {
    const signer = new TradingKeypairSigner();
    await expect(signer.signTransaction("")).rejects.toThrow("INVALID_PAYLOAD");
    await expect(signer.signTransaction("not-a-valid-solana-tx")).rejects.toThrow(
      "TRANSACTION_DESERIALIZE_FAILED"
    );
  });
});

