import {
  HolderDistribution,
  MarketDataHealth,
  PoolInfo,
  TokenLiquidity,
  TokenMetadata,
  TokenPrice,
} from "./types.js";

export interface IMarketDataProvider {
  readonly name: string;

  getTokenMetadata(mint: string): Promise<TokenMetadata>;
  getPrice(mint: string): Promise<TokenPrice>;
  getLiquidity(mint: string): Promise<TokenLiquidity>;
  getHolderDistribution(mint: string): Promise<HolderDistribution>;
  getPoolInformation(mint: string): Promise<PoolInfo[]>;
  checkHealth(): Promise<MarketDataHealth>;
}

