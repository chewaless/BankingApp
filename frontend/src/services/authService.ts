import axiosInstance from '../utils/axios.config';
import { LoginRequest, AuthResponse } from '../types/user.types';

const AUTH_API_URL = 'http://localhost:8081/api/users';

class AuthService {
  async login(loginData: LoginRequest): Promise<AuthResponse> {
    const response = await axiosInstance.post(`${AUTH_API_URL}/login`, loginData);
    
    if (response.data.accessToken) {
      localStorage.setItem('accessToken', response.data.accessToken);
      localStorage.setItem('refreshToken', response.data.refreshToken);
      localStorage.setItem('user', JSON.stringify(response.data.user));
    }
    
    return response.data;
  }

  logout(): void {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
  }

  getCurrentUser() {
    const userStr = localStorage.getItem('user');
    if (userStr) {
      return JSON.parse(userStr);
    }
    return null;
  }

  getToken(): string | null {
    return localStorage.getItem('accessToken');
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }
}

export default new AuthService();
