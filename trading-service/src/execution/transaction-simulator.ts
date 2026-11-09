import { Connection, VersionedTransaction } from "@solana/web3.js";
import { config } from "../config.js";
import { SimulationResult } from "./types.js";

export class TransactionSimulator {
  private readonly connection: Connection;

  constructor(rpcUrl: string = config.solanaRpcUrl) {
    this.connection = new Connection(rpcUrl, "confirmed");
  }

  async simulate(transactionBase64: string): Promise<SimulationResult> {
    try {
      const buffer = Buffer.from(transactionBase64, "base64");
      const transaction = VersionedTransaction.deserialize(buffer);

      const simResponse = await this.connection.simulateTransaction(transaction, {
        sigVerify: false,
        replaceRecentBlockhash: true,
      });

      const value = simResponse.value;
      const success = value.err === null;
      const unitsConsumed = value.unitsConsumed || 0;
      const logs = value.logs || [];

      return {
        success,
        unitsConsumed,
        logs,
        error: value.err ? JSON.stringify(value.err) : undefined,
      };
    } catch (e: any) {
      return {
        success: false,
        unitsConsumed: 0,
        logs: [],
        error: `Simulation failed: ${e.message}`,
      };
    }
  }
}

export const transactionSimulator = new TransactionSimulator();

