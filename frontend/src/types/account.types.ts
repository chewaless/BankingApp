export interface Account {
  accountId: number;
  customerId: number;
  accountNumber: string;
  accountType: string;
  balance: number;
  currency: string;
  status: string;
  minimumBalance: number;
  interestRate: number;
  openDate: string;
  closeDate?: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateAccountRequest {
  customerId: number;
  accountType: string;
  minimumBalance: number;
  interestRate: number;
}
