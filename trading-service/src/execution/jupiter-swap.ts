import { Connection } from "@solana/web3.js";
import crypto from "crypto";
import { config } from "../config.js";
import { ISwapProvider } from "./swap-provider.interface.js";
import { transactionSimulator } from "./transaction-simulator.js";
import {
  BuildSwapRequest,
  BuiltSwapTransaction,
  SimulationResult,
  SwapExecutionResult,
  SwapQuote,
  SwapQuoteRequest,
} from "./types.js";

export class JupiterSwapV2Provider implements ISwapProvider {
  readonly name = "jupiter-v2";

  private readonly swapApiUrl: string;
  private readonly connection: Connection;

  constructor(
    swapApiUrl: string = config.jupiterSwapApiUrl,
    rpcUrl: string = config.solanaRpcUrl
  ) {
    this.swapApiUrl = swapApiUrl;
    this.connection = new Connection(rpcUrl, "confirmed");
  }

  async getQuote(request: SwapQuoteRequest): Promise<SwapQuote> {
    const slippage = request.slippageBps ?? 50; // default 0.5%
    const url = new URL(`${this.swapApiUrl}/quote`);
    url.searchParams.set("inputMint", request.inputMint);
    url.searchParams.set("outputMint", request.outputMint);
    url.searchParams.set("amount", request.amount.toString());
    url.searchParams.set("slippageBps", slippage.toString());

    const res = await fetch(url.toString(), {
      headers: { Accept: "application/json" },
    });

    if (!res.ok) {
      const errText = await res.text();
      throw new Error(`Jupiter Quote API failed (${res.status}): ${errText}`);
    }

    const data = (await res.json()) as any;

    return {
      inputMint: data.inputMint || request.inputMint,
      outputMint: data.outputMint || request.outputMint,
      inAmount: data.inAmount,
      outAmount: data.outAmount,
      priceImpactPct: parseFloat(data.priceImpactPct || "0"),
      slippageBps: data.slippageBps || slippage,
      rawQuote: data,
    };
  }

  async buildSwapTransaction(request: BuildSwapRequest): Promise<BuiltSwapTransaction> {
    const url = `${this.swapApiUrl}/swap`;
    const idempotencyKey = `swap_${crypto.randomUUID()}`;

    const body = {
      quoteResponse: request.quote.rawQuote,
      userPublicKey: request.userPublicKey,
      wrapAndUnwrapSol: request.wrapAndUnwrapSol ?? true,
      prioritizationFeeLamports: request.priorityFeeLamports ?? "auto",
    };

    const res = await fetch(url, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
      },
      body: JSON.stringify(body),
    });

    if (!res.ok) {
      const errText = await res.text();
      throw new Error(`Jupiter Swap Build API failed (${res.status}): ${errText}`);
    }

    const data = (await res.json()) as any;

    if (!data.swapTransaction) {
      throw new Error("Jupiter returned invalid swap transaction: missing swapTransaction payload.");
    }

    return {
      swapTransactionBase64: data.swapTransaction,
      idempotencyKey,
      lastValidBlockHeight: data.lastValidBlockHeight,
    };
  }

  async simulateTransaction(swapTransactionBase64: string): Promise<SimulationResult> {
    return transactionSimulator.simulate(swapTransactionBase64);
  }

  async submitSignedTransaction(signedTransactionBase64: string): Promise<SwapExecutionResult> {
    const buffer = Buffer.from(signedTransactionBase64, "base64");
    const idempotencyKey = `tx_${crypto.randomBytes(8).toString("hex")}`;

    try {
      const signature = await this.connection.sendRawTransaction(buffer, {
        skipPreflight: false,
        maxRetries: 3,
      });

      return {
        signature,
        status: "CONFIRMED",
        idempotencyKey,
      };
    } catch (e: any) {
      return {
        signature: "",
        status: "FAILED",
        idempotencyKey,
        error: `Submission failed: ${e.message}`,
      };
    }
  }
}

export const swapProvider = new JupiterSwapV2Provider();

