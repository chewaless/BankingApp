import axiosInstance from '../utils/axios.config';
import { Account, CreateAccountRequest } from '../types/account.types';

const ACCOUNT_API_URL = 'http://localhost:8083/api/accounts';

class AccountService {
  async createAccount(accountData: CreateAccountRequest): Promise<Account> {
    const response = await axiosInstance.post(ACCOUNT_API_URL, accountData);
    return response.data.account;
  }

  async getAccountById(accountId: number): Promise<Account> {
    const response = await axiosInstance.get(`${ACCOUNT_API_URL}/${accountId}`);
    return response.data;
  }

  async getAccountsByCustomerId(customerId: number): Promise<Account[]> {
    const response = await axiosInstance.get(`${ACCOUNT_API_URL}/customer/${customerId}`);
    return response.data;
  }

  async getAccountBalance(accountId: number): Promise<number> {
    const response = await axiosInstance.get(`${ACCOUNT_API_URL}/${accountId}/balance`);
    return response.data.balance;
  }

  async getAllAccounts(): Promise<Account[]> {
    const response = await axiosInstance.get(ACCOUNT_API_URL);
    return response.data;
  }
}

export default new AccountService();
