export interface IWalletSigner {
  readonly publicKey: string;
  readonly isRevoked: boolean;

  signTransaction(transactionBase64: string): Promise<string>;
  revoke(): void;
}

