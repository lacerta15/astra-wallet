import { config } from "../config.js";
import { RiskCheckParams, RiskCheckResult } from "./types.js";

export class RiskEngine {
  private isKillSwitchActive: boolean = config.emergencyKillSwitch;
  private dailyVolumeSol: number = 0;
  private dailyResetTimestamp: number = Date.now();
  private readonly processedIdempotencyKeys = new Set<string>();

  constructor() {
    this.resetDailyWindowIfNeeded();
  }

  private resetDailyWindowIfNeeded(): void {
    const oneDayMs = 24 * 60 * 60 * 1000;
    if (Date.now() - this.dailyResetTimestamp > oneDayMs) {
      this.dailyVolumeSol = 0;
      this.dailyResetTimestamp = Date.now();
    }
  }

  setKillSwitch(active: boolean): void {
    this.isKillSwitchActive = active;
  }

  getKillSwitch(): boolean {
    return this.isKillSwitchActive;
  }

  getDailyVolume(): number {
    this.resetDailyWindowIfNeeded();
    return this.dailyVolumeSol;
  }

  recordTradeExecution(amountSol: number, idempotencyKey?: string): void {
    this.resetDailyWindowIfNeeded();
    this.dailyVolumeSol += amountSol;
    if (idempotencyKey) {
      this.processedIdempotencyKeys.add(idempotencyKey);
    }
  }

  validateSwap(params: RiskCheckParams): RiskCheckResult {
    this.resetDailyWindowIfNeeded();

    const violations: string[] = [];
    const warnings: string[] = [];

    // 1. Emergency Kill Switch check
    if (this.isKillSwitchActive) {
      violations.push("KILL_SWITCH_ACTIVE: Trading service emergency kill switch is engaged. All trading is paused.");
    }

    // 2. Idempotency duplicate check
    if (params.idempotencyKey && this.processedIdempotencyKeys.has(params.idempotencyKey)) {
      violations.push(`DUPLICATE_ORDER: Idempotency key '${params.idempotencyKey}' has already been executed.`);
    }

    // 3. Per-Trade Cap check
    if (params.amountSol > config.maxTradeAmountSol) {
      violations.push(
        `PER_TRADE_CAP_EXCEEDED: Requested amount ${params.amountSol} SOL exceeds max limit of ${config.maxTradeAmountSol} SOL.`
      );
    }

    // 4. Daily Volume Limit check
    if (this.dailyVolumeSol + params.amountSol > config.maxDailyVolumeSol) {
      violations.push(
        `DAILY_LIMIT_EXCEEDED: Daily volume ${this.dailyVolumeSol + params.amountSol} SOL exceeds 24h ceiling of ${config.maxDailyVolumeSol} SOL.`
      );
    }

    // 5. Slippage Bound check
    if (params.slippageBps > config.maxSlippageBps) {
      violations.push(
        `SLIPPAGE_TOO_HIGH: Requested slippage ${params.slippageBps} bps exceeds protection limit of ${config.maxSlippageBps} bps (3%).`
      );
    }

    // 6. Token Security / Rug-Pull Authority Warnings
    if (params.isTokenMintable) {
      warnings.push("TOKEN_MINTABLE: Mint authority is not revoked. Supply can be inflated by the creator.");
    }
    if (params.isTokenFreezable) {
      warnings.push("TOKEN_FREEZABLE: Freeze authority is active. Accounts can be frozen by the creator.");
    }

    const allowed = violations.length === 0;
    const requiresApproval = warnings.length > 0 || params.amountSol >= 0.5 * config.maxTradeAmountSol;

    return {
      allowed,
      requiresApproval,
      violations,
      warnings,
    };
  }

  reset(): void {
    this.isKillSwitchActive = false;
    this.dailyVolumeSol = 0;
    this.dailyResetTimestamp = Date.now();
    this.processedIdempotencyKeys.clear();
  }
}

export const riskEngine = new RiskEngine();

