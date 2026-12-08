import type { AuthTokenResponse, RoleCode, UserProfile } from '../auth/types';
import { httpClient } from './httpClient';

export interface LoginPayload {
  username: string;
  password: string;
  expectedRole?: RoleCode;
}

export interface RegisterPayload {
  username: string;
  password: string;
  fullName: string;
  phone?: string;
  email?: string;
}

export const authApi = {
  async login(payload: LoginPayload): Promise<AuthTokenResponse> {
    const { data } = await httpClient.post<AuthTokenResponse>('/api/auth/login', payload);
    return data;
  },

  async register(payload: RegisterPayload): Promise<UserProfile> {
    const { data } = await httpClient.post<UserProfile>('/api/auth/register', payload);
    return data;
  },

  async refresh(): Promise<AuthTokenResponse> {
    const { data } = await httpClient.post<AuthTokenResponse>('/api/auth/refresh');
    return data;
  },

  async logout(): Promise<void> {
    await httpClient.post('/api/auth/logout');
  },

  async me(): Promise<UserProfile> {
    const { data } = await httpClient.get<UserProfile>('/api/auth/me');
    return data;
  },
};
