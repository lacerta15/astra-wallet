import dotenv from "dotenv";

dotenv.config();

export const config = {
  port: parseInt(process.env.PORT || "3001", 10),
  solanaRpcUrl: process.env.SOLANA_RPC_URL || "https://api.mainnet-beta.solana.com",
  jupiterPriceApiUrl: process.env.JUPITER_PRICE_API_URL || "https://api.jup.ag/price/v2",
  jupiterSwapApiUrl: process.env.JUPITER_SWAP_API_URL || "https://api.jup.ag/swap/v1",
  
  // Risk & Trading Defaults
  maxTradeAmountSol: parseFloat(process.env.MAX_TRADE_AMOUNT_SOL || "1.0"),
  maxDailyVolumeSol: parseFloat(process.env.MAX_DAILY_VOLUME_SOL || "5.0"),
  maxSlippageBps: parseInt(process.env.MAX_SLIPPAGE_BPS || "300", 10), // 3%
  tradingKeypairSecret: process.env.TRADING_KEYPAIR_SECRET || "",
  emergencyKillSwitch: process.env.EMERGENCY_KILL_SWITCH === "true",

  // Security & Inter-service Auth
  serviceApiKey: process.env.SERVICE_API_KEY || "",

  // Cache TTL in ms
  priceCacheTtlMs: 5_000,
  metadataCacheTtlMs: 300_000, // 5 min
};

