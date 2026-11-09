import { config } from "../config.js";
import { JupiterMarketDataProvider } from "./jupiter-provider.js";
import { IMarketDataProvider } from "./provider.interface.js";
import { SolanaRpcMarketDataProvider } from "./rpc-provider.js";
import {
  HolderDistribution,
  MarketDataHealth,
  PoolInfo,
  TokenLiquidity,
  TokenMetadata,
  TokenPrice,
} from "./types.js";

interface CacheEntry<T> {
  data: T;
  cachedAt: number;
  ttlMs: number;
}

export class CompositeMarketDataProvider implements IMarketDataProvider {
  readonly name = "composite";

  private readonly jupiter: IMarketDataProvider;
  private readonly rpc: IMarketDataProvider;

  private readonly cache = new Map<string, CacheEntry<any>>();

  constructor(
    jupiterProvider?: IMarketDataProvider,
    rpcProvider?: IMarketDataProvider
  ) {
    this.jupiter = jupiterProvider || new JupiterMarketDataProvider();
    this.rpc = rpcProvider || new SolanaRpcMarketDataProvider();
  }

  private getCached<T>(key: string): T | null {
    const entry = this.cache.get(key);
    if (!entry) return null;
    if (Date.now() - entry.cachedAt > entry.ttlMs) {
      this.cache.delete(key);
      return null;
    }
    return entry.data as T;
  }

  private setCache<T>(key: string, data: T, ttlMs: number): void {
    this.cache.set(key, { data, cachedAt: Date.now(), ttlMs });
  }

  async getPrice(mint: string): Promise<TokenPrice> {
    const cacheKey = `price:${mint}`;
    const cached = this.getCached<TokenPrice>(cacheKey);
    if (cached) return cached;

    // Fetch primary price from Jupiter
    const price = await this.jupiter.getPrice(mint);
    this.setCache(cacheKey, price, config.priceCacheTtlMs);
    return price;
  }

  async getTokenMetadata(mint: string): Promise<TokenMetadata> {
    const cacheKey = `meta:${mint}`;
    const cached = this.getCached<TokenMetadata>(cacheKey);
    if (cached) return cached;

    // Use RPC for authoritative mint and freeze authority
    try {
      const rpcMeta = await this.rpc.getTokenMetadata(mint);
      this.setCache(cacheKey, rpcMeta, config.metadataCacheTtlMs);
      return rpcMeta;
    } catch {
      // Fallback to Jupiter metadata if RPC fails
      const jupMeta = await this.jupiter.getTokenMetadata(mint);
      this.setCache(cacheKey, jupMeta, config.metadataCacheTtlMs);
      return jupMeta;
    }
  }

  async getLiquidity(mint: string): Promise<TokenLiquidity> {
    return this.jupiter.getLiquidity(mint);
  }

  async getHolderDistribution(mint: string): Promise<HolderDistribution> {
    const cacheKey = `holders:${mint}`;
    const cached = this.getCached<HolderDistribution>(cacheKey);
    if (cached) return cached;

    const holders = await this.rpc.getHolderDistribution(mint);
    this.setCache(cacheKey, holders, 60_000); // 1 minute TTL
    return holders;
  }

  async getPoolInformation(mint: string): Promise<PoolInfo[]> {
    return this.jupiter.getPoolInformation(mint);
  }

  async checkHealth(): Promise<MarketDataHealth> {
    const cacheKey = "health:market_data";
    const cached = this.getCached<MarketDataHealth>(cacheKey);
    if (cached) return cached;

    const [jupHealth, rpcHealth] = await Promise.all([
      this.jupiter.checkHealth(),
      this.rpc.checkHealth(),
    ]);

    const isHealthy = jupHealth.status === "HEALTHY" && rpcHealth.status === "HEALTHY";
    const isDegraded = jupHealth.status === "HEALTHY" || rpcHealth.status === "HEALTHY";

    const result: MarketDataHealth = {
      provider: this.name,
      status: isHealthy ? "HEALTHY" : isDegraded ? "DEGRADED" : "DOWN",
      latencyMs: Math.max(jupHealth.latencyMs, rpcHealth.latencyMs),
      error: !isHealthy ? `Jup: ${jupHealth.status}, RPC: ${rpcHealth.status}` : undefined,
    };
    this.setCache(cacheKey, result, 3_000); // 3-second TTL cache to prevent outbound RPC congestion
    return result;
  }

  clearCache(): void {
    this.cache.clear();
  }
}

export const marketDataProvider = new CompositeMarketDataProvider();

