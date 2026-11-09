import {
  BuildSwapRequest,
  BuiltSwapTransaction,
  SimulationResult,
  SwapExecutionResult,
  SwapQuote,
  SwapQuoteRequest,
} from "./types.js";

export interface ISwapProvider {
  readonly name: string;

  getQuote(request: SwapQuoteRequest): Promise<SwapQuote>;
  buildSwapTransaction(request: BuildSwapRequest): Promise<BuiltSwapTransaction>;
  simulateTransaction(swapTransactionBase64: string): Promise<SimulationResult>;
  submitSignedTransaction(signedTransactionBase64: string): Promise<SwapExecutionResult>;
}

