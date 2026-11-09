export interface RiskCheckParams {
  inputMint: string;
  outputMint: string;
  amountSol: number;
  slippageBps: number;
  idempotencyKey?: string;
  isTokenMintable?: boolean;
  isTokenFreezable?: boolean;
}

export interface RiskCheckResult {
  allowed: boolean;
  requiresApproval: boolean;
  violations: string[];
  warnings: string[];
}

