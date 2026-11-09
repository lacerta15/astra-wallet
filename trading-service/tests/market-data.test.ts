import { describe, expect, it, vi } from "vitest";
import { CompositeMarketDataProvider } from "../src/market-data/composite-provider.js";
import { IMarketDataProvider } from "../src/market-data/provider.interface.js";
import {
  HolderDistribution,
  MarketDataHealth,
  PoolInfo,
  TokenLiquidity,
  TokenMetadata,
  TokenPrice,
} from "../src/market-data/types.js";

class MockProvider implements IMarketDataProvider {
  readonly name = "mock";
  priceCalls = 0;

  async getPrice(mint: string): Promise<TokenPrice> {
    this.priceCalls++;
    return {
      mint,
      priceUsd: 185.5,
      priceSol: 1.0,
      source: "mock",
      timestamp: Date.now(),
    };
  }

  async getTokenMetadata(mint: string): Promise<TokenMetadata> {
    return {
      mint,
      name: "Mock Token",
      symbol: "MOCK",
      decimals: 9,
      mintAuthority: null,
      freezeAuthority: null,
      isMintable: false,
      isFreezable: false,
    };
  }

  async getLiquidity(mint: string): Promise<TokenLiquidity> {
    return {
      mint,
      liquidityUsd: 500000,
      volume24hUsd: 1200000,
      source: "mock",
      timestamp: Date.now(),
    };
  }

  async getHolderDistribution(mint: string): Promise<HolderDistribution> {
    return {
      mint,
      totalSupply: 1000000000,
      top10Percentage: 35.5,
      topHolders: [
        { address: "Holder111111111111111111111111111111111111", amount: 150000000, percentage: 15.0 },
      ],
      isConcentrated: false,
    };
  }

  async getPoolInformation(mint: string): Promise<PoolInfo[]> {
    return [
      {
        poolId: "pool_01",
        dex: "Raydium",
        baseMint: mint,
        quoteMint: "So11111111111111111111111111111111111111112",
        tvlUsd: 500000,
      },
    ];
  }

  async checkHealth(): Promise<MarketDataHealth> {
    return { provider: "mock", status: "HEALTHY", latencyMs: 2.5 };
  }
}

describe("CompositeMarketDataProvider", () => {
  it("should cache prices within TTL", async () => {
    const mock = new MockProvider();
    const composite = new CompositeMarketDataProvider(mock, mock);

    const p1 = await composite.getPrice("So11111111111111111111111111111111111111112");
    expect(p1.priceUsd).toBe(185.5);
    expect(mock.priceCalls).toBe(1);

    // Second call must be served from cache without invoking provider
    const p2 = await composite.getPrice("So11111111111111111111111111111111111111112");
    expect(p2.priceUsd).toBe(185.5);
    expect(mock.priceCalls).toBe(1);
  });

  it("should aggregate health checks", async () => {
    const mock = new MockProvider();
    const composite = new CompositeMarketDataProvider(mock, mock);

    const health = await composite.checkHealth();
    expect(health.status).toBe("HEALTHY");
    expect(health.provider).toBe("composite");
  });

  it("should identify holder concentration properly", async () => {
    const mock = new MockProvider();
    const composite = new CompositeMarketDataProvider(mock, mock);

    const holders = await composite.getHolderDistribution("mint_abc");
    expect(holders.top10Percentage).toBe(35.5);
    expect(holders.isConcentrated).toBe(false);
  });
});

