import { config } from "../config.js";
import { IMarketDataProvider } from "./provider.interface.js";
import {
  HolderDistribution,
  MarketDataHealth,
  PoolInfo,
  TokenLiquidity,
  TokenMetadata,
  TokenPrice,
} from "./types.js";

export class JupiterMarketDataProvider implements IMarketDataProvider {
  readonly name = "jupiter";

  private readonly priceApiUrl: string;

  constructor(priceApiUrl: string = config.jupiterPriceApiUrl) {
    this.priceApiUrl = priceApiUrl;
  }

  async getPrice(mint: string): Promise<TokenPrice> {
    const url = `${this.priceApiUrl}?ids=${encodeURIComponent(mint)}&showExtraInfo=true`;

    try {
      const res = await fetch(url, { headers: { Accept: "application/json" } });
      if (res.ok) {
        const data = (await res.json()) as any;
        const tokenData = data.data?.[mint];
        if (tokenData && tokenData.price !== undefined) {
          const priceUsd = parseFloat(tokenData.price);
          const solPriceUsd = parseFloat(data.data?.["So11111111111111111111111111111111111111112"]?.price || "180");
          const priceSol = solPriceUsd > 0 ? priceUsd / solPriceUsd : 0;
          return {
            mint,
            priceUsd,
            priceSol,
            source: "jupiter-v2",
            timestamp: Date.now(),
          };
        }
      }
    } catch {
      // Fallback to DexScreener
    }

    // DexScreener High-Availability Fallback
    try {
      const dexRes = await fetch(`https://api.dexscreener.com/latest/dex/tokens/${mint}`);
      if (dexRes.ok) {
        const dexData = (await dexRes.json()) as any;
        const pair = dexData.pairs?.[0];
        if (pair) {
          const priceUsd = parseFloat(pair.priceUsd || "0");
          const priceNative = parseFloat(pair.priceNative || "0");
          return {
            mint,
            priceUsd,
            priceSol: priceNative > 0 ? priceNative : (priceUsd / 180),
            source: "dexscreener-realtime",
            timestamp: Date.now(),
          };
        }
      }
    } catch {
      // ignore
    }

    throw new Error(`Real-time price not found for mint: ${mint}`);
  }

  async getTokenMetadata(mint: string): Promise<TokenMetadata> {
    // Jupiter provides basic metadata via token list or price extra info
    return {
      mint,
      name: "Solana Token",
      symbol: mint.slice(0, 4).toUpperCase(),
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
      liquidityUsd: 0,
      volume24hUsd: 0,
      source: "jupiter-v2",
      timestamp: Date.now(),
    };
  }

  async getHolderDistribution(mint: string): Promise<HolderDistribution> {
    return {
      mint,
      totalSupply: 0,
      top10Percentage: 0,
      topHolders: [],
      isConcentrated: false,
    };
  }

  async getPoolInformation(mint: string): Promise<PoolInfo[]> {
    return [];
  }

  async checkHealth(): Promise<MarketDataHealth> {
    const start = Date.now();
    try {
      // Test ping against SOL mint
      const solMint = "So11111111111111111111111111111111111111112";
      const url = `${this.priceApiUrl}?ids=${solMint}`;
      const res = await fetch(url);
      const latency = Date.now() - start;

      if (res.ok) {
        return { provider: this.name, status: "HEALTHY", latencyMs: latency };
      }
      return {
        provider: this.name,
        status: "DEGRADED",
        latencyMs: latency,
        error: `HTTP ${res.status}`,
      };
    } catch (e: any) {
      return {
        provider: this.name,
        status: "DOWN",
        latencyMs: Date.now() - start,
        error: e.message,
      };
    }
  }
}

