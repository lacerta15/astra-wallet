import { Connection, PublicKey } from "@solana/web3.js";
import { config } from "../config.js";
import { IMarketDataProvider } from "./provider.interface.js";
import {
  HolderDistribution,
  MarketDataHealth,
  PoolInfo,
  TokenHolder,
  TokenLiquidity,
  TokenMetadata,
  TokenPrice,
} from "./types.js";

export class SolanaRpcMarketDataProvider implements IMarketDataProvider {
  readonly name = "solana-rpc";

  private readonly connection: Connection;

  constructor(rpcUrl: string = config.solanaRpcUrl) {
    this.connection = new Connection(rpcUrl, "confirmed");
  }

  async getTokenMetadata(mint: string): Promise<TokenMetadata> {
    const mintPubkey = new PublicKey(mint);
    const info = await this.connection.getAccountInfo(mintPubkey);

    if (!info) {
      throw new Error(`Token mint account not found on-chain: ${mint}`);
    }

    // Parse SPL Token Mint Account (82 bytes)
    // 0..36: Mint Authority option (4 bytes boolean + 32 bytes pubkey)
    // 36..44: Supply (u64 little-endian)
    // 44: Decimals (u8)
    // 45: IsInitialized (bool)
    // 46..82: Freeze Authority option (4 bytes boolean + 32 bytes pubkey)
    const data = info.data;
    const hasMintAuth = data.readUInt32LE(0) !== 0;
    const mintAuthority = hasMintAuth ? new PublicKey(data.subarray(4, 36)).toBase58() : null;

    const decimals = data.readUInt8(44);

    const hasFreezeAuth = data.readUInt32LE(46) !== 0;
    const freezeAuthority = hasFreezeAuth ? new PublicKey(data.subarray(50, 82)).toBase58() : null;

    return {
      mint,
      name: `Token ${mint.slice(0, 6)}...`,
      symbol: mint.slice(0, 4).toUpperCase(),
      decimals,
      mintAuthority,
      freezeAuthority,
      isMintable: hasMintAuth,
      isFreezable: hasFreezeAuth,
    };
  }

  async getPrice(mint: string): Promise<TokenPrice> {
    // Solana RPC does not provide aggregate fiat prices directly
    return {
      mint,
      priceUsd: 0,
      priceSol: 0,
      source: "solana-rpc",
      timestamp: Date.now(),
    };
  }

  async getLiquidity(mint: string): Promise<TokenLiquidity> {
    return {
      mint,
      liquidityUsd: 0,
      volume24hUsd: 0,
      source: "solana-rpc",
      timestamp: Date.now(),
    };
  }

  async getHolderDistribution(mint: string): Promise<HolderDistribution> {
    const mintPubkey = new PublicKey(mint);
    const largestAccounts = await this.connection.getTokenLargestAccounts(mintPubkey);

    const holders: TokenHolder[] = [];
    let top10Amount = 0;

    const supplyInfo = await this.connection.getTokenSupply(mintPubkey);
    const totalSupply = supplyInfo.value.uiAmount || 0;

    for (let i = 0; i < largestAccounts.value.length; i++) {
      const item = largestAccounts.value[i];
      const amount = item.uiAmount || 0;
      const percentage = totalSupply > 0 ? (amount / totalSupply) * 100 : 0;

      if (i < 10) {
        top10Amount += amount;
      }

      holders.push({
        address: item.address.toBase58(),
        amount,
        percentage,
      });
    }

    const top10Percentage = totalSupply > 0 ? (top10Amount / totalSupply) * 100 : 0;
    const isConcentrated = top10Percentage > 50.0;

    return {
      mint,
      totalSupply,
      top10Percentage,
      topHolders: holders.slice(0, 10),
      isConcentrated,
    };
  }

  async getPoolInformation(mint: string): Promise<PoolInfo[]> {
    return [];
  }

  async checkHealth(): Promise<MarketDataHealth> {
    const start = Date.now();
    try {
      await this.connection.getSlot();
      return {
        provider: this.name,
        status: "HEALTHY",
        latencyMs: Date.now() - start,
      };
    } catch (e: any) {
      return {
        provider: this.name,
        status: "DEGRADED",
        latencyMs: Date.now() - start,
        error: e.message,
      };
    }
  }
}

