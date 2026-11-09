import { Keypair, VersionedTransaction } from "@solana/web3.js";
import bs58 from "bs58";
import { config } from "../config.js";
import { IWalletSigner } from "./signer.interface.js";

export class TradingKeypairSigner implements IWalletSigner {
  private keypair: Keypair;
  private _isRevoked: boolean = false;

  constructor(secretKeyString?: string) {
    const secret = secretKeyString || config.tradingKeypairSecret;
    if (secret && secret.trim().length > 0) {
      try {
        if (secret.startsWith("[")) {
          const secretBytes = Uint8Array.from(JSON.parse(secret));
          this.keypair = Keypair.fromSecretKey(secretBytes);
        } else {
          const secretBytes = bs58.decode(secret);
          this.keypair = Keypair.fromSecretKey(secretBytes);
        }
      } catch (e: any) {
        throw new Error(`Failed to load trading keypair: ${e.message}`);
      }
    } else {
      // Ephemeral fallback keypair for testing
      this.keypair = Keypair.generate();
    }
  }

  get publicKey(): string {
    return this.keypair.publicKey.toBase58();
  }

  get isRevoked(): boolean {
    return this._isRevoked;
  }

  revoke(): void {
    this._isRevoked = true;
  }

  unrevoke(): void {
    this._isRevoked = false;
  }

  async signTransaction(transactionBase64: string): Promise<string> {
    if (this._isRevoked) {
      throw new Error("WALLET_REVOKED: This trading keypair has been revoked by security policy.");
    }

    if (!transactionBase64 || typeof transactionBase64 !== "string") {
      throw new Error("INVALID_PAYLOAD: Missing or invalid transactionBase64 string.");
    }

    const buffer = Buffer.from(transactionBase64, "base64");
    if (buffer.length === 0 || buffer.length > 2048) {
      throw new Error("INVALID_TRANSACTION_SIZE: Transaction byte size out of bounds.");
    }

    let transaction: VersionedTransaction;
    try {
      transaction = VersionedTransaction.deserialize(buffer);
    } catch (e: any) {
      throw new Error(`TRANSACTION_DESERIALIZE_FAILED: Malformed transaction payload: ${e.message}`);
    }

    // Security check: Verify that this signer is expected to sign this transaction
    const accountKeys = transaction.message.staticAccountKeys;
    const signerPubKeyStr = this.keypair.publicKey.toBase58();
    const isSignerPresent = accountKeys.some((k) => k.toBase58() === signerPubKeyStr);

    if (!isSignerPresent) {
      throw new Error(
        "SIGNER_MISMATCH: Server keypair is not declared as a valid account in the transaction."
      );
    }

    transaction.sign([this.keypair]);

    const signedBytes = transaction.serialize();
    return Buffer.from(signedBytes).toString("base64");
  }
}

export const tradingKeypairSigner = new TradingKeypairSigner();

