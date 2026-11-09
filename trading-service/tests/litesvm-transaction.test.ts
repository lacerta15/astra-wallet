import { describe, it, expect, beforeEach } from "vitest";
import { Keypair, LAMPORTS_PER_SOL } from "@solana/web3.js";
import { liteSVM } from "../src/testing/litesvm-simulator.js";

describe("LiteSVM Solana Transaction Testing Suite", () => {
  beforeEach(() => {
    liteSVM.reset();
  });

  it("should airdrop lamports and update account balance instantly in-process", () => {
    const wallet = Keypair.generate();
    const airdropAmount = BigInt(2 * LAMPORTS_PER_SOL); // 2 SOL

    liteSVM.airdrop(wallet.publicKey, airdropAmount);
    const balance = liteSVM.getBalance(wallet.publicKey);

    expect(balance).toBe(airdropAmount);
  });

  it("should execute a valid SOL transfer and deduct transaction fees", () => {
    const sender = Keypair.generate();
    const recipient = Keypair.generate();
    const initialFunds = BigInt(5 * LAMPORTS_PER_SOL);
    const transferAmount = BigInt(1 * LAMPORTS_PER_SOL);

    liteSVM.airdrop(sender.publicKey, initialFunds);

    const result = liteSVM.transferSol({
      from: sender,
      to: recipient.publicKey,
      lamports: transferAmount,
    });

    expect(result.success).toBe(true);
    expect(result.signature).toContain("litesvm_tx_");
    expect(result.unitsConsumed).toBe(450);
    expect(result.feeLamports).toBe(5_000n);

    // Verify recipient balance
    expect(liteSVM.getBalance(recipient.publicKey)).toBe(transferAmount);

    // Verify sender balance has transfer + fee deducted
    const expectedSenderBalance = initialFunds - transferAmount - 5_000n;
    expect(liteSVM.getBalance(sender.publicKey)).toBe(expectedSenderBalance);
  });

  it("should reject transfer when sender has insufficient funds for transfer + fee", () => {
    const sender = Keypair.generate();
    const recipient = Keypair.generate();
    const smallFunds = 1_000n; // Less than fee (5,000)
    const transferAmount = 10_000n;

    liteSVM.airdrop(sender.publicKey, smallFunds);

    const result = liteSVM.transferSol({
      from: sender,
      to: recipient.publicKey,
      lamports: transferAmount,
    });

    expect(result.success).toBe(false);
    expect(result.error).toContain("InsufficientFundsForFee");
    expect(liteSVM.getBalance(recipient.publicKey)).toBe(0n);
  });

  it("should simulate SPL Token transfers with mint verification and owner authorization", () => {
    const tokenOwner = Keypair.generate();
    const recipientWallet = Keypair.generate();
    const usdcMint = "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v";
    const srcTokenAccount = "src_token_acc_usdc_01";
    const dstTokenAccount = "dst_token_acc_usdc_02";

    // Fund payer with SOL for fees
    liteSVM.airdrop(tokenOwner.publicKey, BigInt(1 * LAMPORTS_PER_SOL));

    // Seed 1,000 USDC (6 decimals = 1,000,000,000 units)
    liteSVM.setTokenBalance(srcTokenAccount, usdcMint, tokenOwner.publicKey.toBase58(), 1_000_000_000n, 6);

    // Execute transfer of 250 USDC
    const transferAmount = 250_000_000n;
    const result = liteSVM.transferSplToken({
      sourceAccount: srcTokenAccount,
      destinationAccount: dstTokenAccount,
      owner: tokenOwner,
      amount: transferAmount,
    });

    expect(result.success).toBe(true);
    expect(result.unitsConsumed).toBe(4_500);
    expect(liteSVM.getTokenBalance(dstTokenAccount)).toBe(transferAmount);
    expect(liteSVM.getTokenBalance(srcTokenAccount)).toBe(750_000_000n);
  });

  it("should reject SPL Token transfer if unauthorized signer attempts to transfer tokens", () => {
    const trueOwner = Keypair.generate();
    const attacker = Keypair.generate();
    const tokenAccount = "vault_token_acc_01";

    liteSVM.airdrop(attacker.publicKey, BigInt(1 * LAMPORTS_PER_SOL));
    liteSVM.setTokenBalance(tokenAccount, "mint_xyz", trueOwner.publicKey.toBase58(), 500_000n);

    const result = liteSVM.transferSplToken({
      sourceAccount: tokenAccount,
      destinationAccount: "attacker_token_acc",
      owner: attacker, // Attacker signature
      amount: 100_000n,
    });

    expect(result.success).toBe(false);
    expect(result.error).toContain("Owner mismatch");
  });

  it("should achieve microsecond execution performance across 100 simulated transactions", () => {
    const sender = Keypair.generate();
    liteSVM.airdrop(sender.publicKey, BigInt(100 * LAMPORTS_PER_SOL));

    // Pre-generate recipient public keys so we measure pure SVM execution time
    const recipients = Array.from({ length: 100 }, () => Keypair.generate().publicKey);

    const startTime = performance.now();
    for (let i = 0; i < 100; i++) {
      const res = liteSVM.transferSol({
        from: sender,
        to: recipients[i],
        lamports: 1_000_000n,
      });
      expect(res.success).toBe(true);
    }

    const durationMs = performance.now() - startTime;
    // 100 in-process transactions should execute in under 50ms (< 0.5ms per tx)
    expect(durationMs).toBeLessThan(50);
  });
});
