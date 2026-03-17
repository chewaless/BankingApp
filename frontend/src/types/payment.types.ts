export interface Payment {
  paymentId: number;
  fromAccountId?: number;
  toAccountId?: number;
  amount: number;
  currency: string;
  transactionType: string;
  status: string;
  description: string;
  referenceNumber: string;
  transactionDate: string;
  createdAt: string;
  updatedAt: string;
}

export interface TransferRequest {
  fromAccountId: number;
  toAccountId: number;
  amount: number;
  description?: string;
}

export interface DepositRequest {
  toAccountId: number;
  amount: number;
  description?: string;
}

export interface WithdrawRequest {
  fromAccountId: number;
  amount: number;
  description?: string;
}
