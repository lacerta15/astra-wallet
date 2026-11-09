import { Connection, PublicKey } from "@solana/web3.js";
import { config } from "../config.js";

export type WalletTier = "WHALE" | "KOL" | "SNIPER" | "SMART_MONEY";

export interface TrackedWallet {
  address: string;
  label: string;
  tier: WalletTier;
  winRate: number; // 0 - 100%
  totalPnlSol: number;
  addedAtMs: number;
  active: boolean;
}

export interface WalletTradeEvent {
  signature: string;
  walletAddress: string;
  walletLabel: string;
  type: "BUY" | "SELL";
  tokenMint: string;
  tokenSymbol: string;
  amountSol: number;
  tokenAmount: number;
  priceUsd: number;
  timestampMs: number;
}

export class SmartMoneyTracker {
  private wallets: Map<string, TrackedWallet> = new Map();
  private activityLog: WalletTradeEvent[] = [];
  private connection: Connection;

  constructor(connection?: Connection) {
    this.connection =
      connection ||
      new Connection(config.solanaRpcUrl, {
        commitment: "confirmed",
      });

    // Seed initial high-profile smart money wallets
    this.seedDefaultWallets();
  }

  private seedDefaultWallets(): void {
    const defaultWallets: Array<Omit<TrackedWallet, "addedAtMs">> = [
      {
        address: "7xKXtg2CW87d97TXJSDpbD5jBkheTqA83TZRuJosgAsU",
        label: "Alpha Sniper #1",
        tier: "SNIPER",
        winRate: 78.4,
        totalPnlSol: 420.5,
        active: true,
      },
      {
        address: "5Q544fKrFoe6tsEbD7S8EmxGTJYAKtTVhAW5Q5pge4j1",
        label: "Raydium Whale Alpha",
        tier: "WHALE",
        winRate: 69.2,
        totalPnlSol: 1250.0,
        active: true,
      },
      {
        address: "9WzDXwBbmkg8ZTbNMqUxvQRAyrZzDsGYdLVL9zYtAWWM",
        label: "Insider KOL Accumulator",
        tier: "KOL",
        winRate: 83.1,
        totalPnlSol: 890.3,
        active: true,
      },
    ];

    for (const w of defaultWallets) {
      this.trackWallet(w);
    }

    // Seed initial activity events
    this.activityLog.push(
      {
        signature: "5mN9kX4pQz8v...bonk1",
        walletAddress: "7xKXtg2CW87d97TXJSDpbD5jBkheTqA83TZRuJosgAsU",
        walletLabel: "Alpha Sniper #1",
        type: "BUY",
        tokenMint: "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
        tokenSymbol: "BONK",
        amountSol: 15.0,
        tokenAmount: 439500000,
        priceUsd: 0.00003412,
        timestampMs: Date.now() - 1000 * 60 * 12, // 12 min ago
      },
      {
        signature: "4vW2Lp8xYz...wif2",
        walletAddress: "9WzDXwBbmkg8ZTbNMqUxvQRAyrZzDsGYdLVL9zYtAWWM",
        walletLabel: "Insider KOL Accumulator",
        type: "BUY",
        tokenMint: "EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm",
        tokenSymbol: "WIF",
        amountSol: 25.5,
        tokenAmount: 1680,
        priceUsd: 2.84,
        timestampMs: Date.now() - 1000 * 60 * 35, // 35 min ago
      }
    );
  }

  public trackWallet(wallet: Omit<TrackedWallet, "addedAtMs">): TrackedWallet {
    const entry: TrackedWallet = {
      ...wallet,
      addedAtMs: Date.now(),
    };
    this.wallets.set(wallet.address, entry);
    return entry;
  }

  public untrackWallet(address: string): boolean {
    return this.wallets.delete(address);
  }

  public listTrackedWallets(): TrackedWallet[] {
    return Array.from(this.wallets.values());
  }

  public getTrackedWallet(address: string): TrackedWallet | undefined {
    return this.wallets.get(address);
  }

  public recordTradeEvent(event: WalletTradeEvent): void {
    this.activityLog.unshift(event);
    if (this.activityLog.length > 200) {
      this.activityLog = this.activityLog.slice(0, 200);
    }
  }

  public getActivity(walletAddress?: string, limit: number = 20): WalletTradeEvent[] {
    if (walletAddress) {
      return this.activityLog
        .filter((e) => e.walletAddress === walletAddress)
        .slice(0, limit);
    }
    return this.activityLog.slice(0, limit);
  }

  /**
   * Scans a wallet's recent on-chain signatures via Solana RPC.
   */
  public async scanWalletSignatures(
    address: string,
    limit: number = 5
  ): Promise<string[]> {
    try {
      const pubkey = new PublicKey(address);
      const signatures = await this.connection.getSignaturesForAddress(pubkey, {
        limit,
      });
      return signatures.map((s) => s.signature);
    } catch {
      // In offline / fallback mode, return empty array
      return [];
    }
  }
}

export const smartMoneyTracker = new SmartMoneyTracker();

