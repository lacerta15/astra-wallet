import { z } from "zod";

export const TokenQuerySchema = z.object({
  mint: z.string().min(32, "Invalid Solana mint address"),
});

export const SwapQuoteRequestSchema = z.object({
  inputMint: z.string().min(32),
  outputMint: z.string().min(32),
  amount: z.union([z.number().positive(), z.string().regex(/^\d+$/)]),
  slippageBps: z.number().int().min(1).max(5000).optional(),
});

export const BuildSwapRequestSchema = z.object({
  quote: z.object({
    inputMint: z.string(),
    outputMint: z.string(),
    inAmount: z.string(),
    outAmount: z.string(),
    priceImpactPct: z.number(),
    slippageBps: z.number(),
    rawQuote: z.any(),
  }),
  userPublicKey: z.string().min(32),
  wrapAndUnwrapSol: z.boolean().optional(),
  priorityFeeLamports: z.number().int().nonnegative().optional(),
});

export const SimulateRequestSchema = z.object({
  transactionBase64: z.string().min(1),
});

export const ExecuteSwapRequestSchema = z.object({
  transactionBase64: z.string().min(1),
  signLocally: z.boolean().optional(),
  idempotencyKey: z.string().min(1),
  amountSol: z.number().nonnegative(),
});

export const KillSwitchRequestSchema = z.object({
  active: z.boolean(),
});

export const TrackWalletRequestSchema = z.object({
  address: z.string().min(32, "Invalid Solana wallet address"),
  label: z.string().min(1, "Label is required"),
  tier: z.enum(["WHALE", "KOL", "SNIPER", "SMART_MONEY"]).default("SMART_MONEY"),
  winRate: z.number().min(0).max(100).default(50),
  totalPnlSol: z.number().default(0),
  active: z.boolean().default(true),
});

export const SmartMoneyQuerySchema = z.object({
  address: z.string().min(32).optional(),
  limit: z.coerce.number().int().min(1).max(100).default(20),
});


