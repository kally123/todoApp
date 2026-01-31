import { userApi } from '@/src/lib/api';
import { RegisterRequest, LoginRequest, AuthResponse, User } from '@/src/types';

export const authService = {
  register: async (data: RegisterRequest): Promise<AuthResponse> => {
    const response = await userApi.post<AuthResponse>('/auth/register', data);
    return response.data;
  },

  login: async (data: LoginRequest): Promise<AuthResponse> => {
    const response = await userApi.post<AuthResponse>('/auth/login', data);
    return response.data;
  },

  getCurrentUser: async (): Promise<User> => {
    const response = await userApi.get<User>('/users/me');
    return response.data;
  },
};
