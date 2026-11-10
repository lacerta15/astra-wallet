import { z } from "zod";

const SOLANA_PUBKEY_REGEX = /^[1-9A-HJ-NP-Za-km-z]{32,44}$/;
const solanaAddress = (fieldName: string) =>
  z.string()
    .refine((val) => !val.startsWith("0x") && !val.startsWith("0X"), {
      message: `${fieldName}: EVM address (0x...) not supported. ASTRA is Solana-exclusive.`,
    })
    .refine((val) => SOLANA_PUBKEY_REGEX.test(val), {
      message: `${fieldName}: Invalid Solana Base58 address (must be 32-44 Base58 chars).`,
    });

export const TokenQuerySchema = z.object({
  mint: solanaAddress("mint"),
});

export const SwapQuoteRequestSchema = z.object({
  inputMint: solanaAddress("inputMint"),
  outputMint: solanaAddress("outputMint"),
  amount: z.union([z.number().positive(), z.string().regex(/^\d+$/)]),
  slippageBps: z.number().int().min(1).max(5000).optional(),
});

export const BuildSwapRequestSchema = z.object({
  quote: z.object({
    inputMint: solanaAddress("quote.inputMint"),
    outputMint: solanaAddress("quote.outputMint"),
    inAmount: z.string(),
    outAmount: z.string(),
    priceImpactPct: z.number(),
    slippageBps: z.number(),
    rawQuote: z.any(),
  }),
  userPublicKey: solanaAddress("userPublicKey"),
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
  address: solanaAddress("address"),
  label: z.string().min(1, "Label is required"),
  tier: z.enum(["WHALE", "KOL", "SNIPER", "SMART_MONEY"]).default("SMART_MONEY"),
  winRate: z.number().min(0).max(100).default(50),
  totalPnlSol: z.number().default(0),
  active: z.boolean().default(true),
});

export const SmartMoneyQuerySchema = z.object({
  address: solanaAddress("address").optional(),
  limit: z.coerce.number().int().min(1).max(100).default(20),
});


