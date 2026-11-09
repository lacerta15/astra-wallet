export interface SwapQuoteRequest {
  inputMint: string;
  outputMint: string;
  amount: number | string; // in raw atomic units or formatted
  slippageBps?: number;
}

export interface SwapQuote {
  inputMint: string;
  outputMint: string;
  inAmount: string;
  outAmount: string;
  priceImpactPct: number;
  slippageBps: number;
  rawQuote: any;
}

export interface BuildSwapRequest {
  quote: SwapQuote;
  userPublicKey: string;
  wrapAndUnwrapSol?: boolean;
  priorityFeeLamports?: number;
}

export interface BuiltSwapTransaction {
  swapTransactionBase64: string;
  idempotencyKey: string;
  lastValidBlockHeight?: number;
}

export interface SimulationResult {
  success: boolean;
  unitsConsumed: number;
  logs: string[];
  error?: string;
}

export interface SwapExecutionResult {
  signature: string;
  status: "CONFIRMED" | "FAILED" | "PENDING";
  idempotencyKey: string;
  error?: string;
}

