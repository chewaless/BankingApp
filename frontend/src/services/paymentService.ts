import axiosInstance from '../utils/axios.config';
import { Payment, TransferRequest, DepositRequest, WithdrawRequest } from '../types/payment.types';

const PAYMENT_API_URL = 'http://localhost:8084/api/payments';

class PaymentService {
  async deposit(depositData: DepositRequest): Promise<Payment> {
    const response = await axiosInstance.post(`${PAYMENT_API_URL}/deposit`, depositData);
    return response.data.payment;
  }

  async withdraw(withdrawData: WithdrawRequest): Promise<Payment> {
    const response = await axiosInstance.post(`${PAYMENT_API_URL}/withdraw`, withdrawData);
    return response.data.payment;
  }

  async transfer(transferData: TransferRequest): Promise<Payment> {
    const response = await axiosInstance.post(`${PAYMENT_API_URL}/transfer`, transferData);
    return response.data.payment;
  }

  async getTransactionsByAccountId(accountId: number): Promise<Payment[]> {
    const response = await axiosInstance.get(`${PAYMENT_API_URL}/account/${accountId}`);
    return response.data;
  }

  async getPaymentById(paymentId: number): Promise<Payment> {
    const response = await axiosInstance.get(`${PAYMENT_API_URL}/${paymentId}`);
    return response.data;
  }

  async getAllPayments(): Promise<Payment[]> {
    const response = await axiosInstance.get(PAYMENT_API_URL);
    return response.data;
  }
}

export default new PaymentService();
