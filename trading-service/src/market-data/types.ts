export interface TokenMetadata {
  mint: string;
  name: string;
  symbol: string;
  decimals: number;
  logoUri?: string;
  mintAuthority: string | null;
  freezeAuthority: string | null;
  isMintable: boolean;
  isFreezable: boolean;
}

export interface TokenPrice {
  mint: string;
  priceUsd: number;
  priceSol: number;
  source: string;
  timestamp: number;
  hasConflict?: boolean;
}

export interface TokenLiquidity {
  mint: string;
  liquidityUsd: number;
  volume24hUsd: number;
  source: string;
  timestamp: number;
}

export interface TokenHolder {
  address: string;
  amount: number;
  percentage: number;
}

export interface HolderDistribution {
  mint: string;
  totalSupply: number;
  top10Percentage: number;
  topHolders: TokenHolder[];
  isConcentrated: boolean;
}

export interface PoolInfo {
  poolId: string;
  dex: string;
  baseMint: string;
  quoteMint: string;
  tvlUsd: number;
}

export interface MarketDataHealth {
  provider: string;
  status: "HEALTHY" | "DEGRADED" | "DOWN";
  latencyMs: number;
  error?: string;
}

