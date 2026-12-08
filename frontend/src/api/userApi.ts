import type { RoleCode } from '../auth/types';
import { httpClient } from './httpClient';

export interface AdminUser {
  id: number;
  username: string;
  fullName: string;
  phone: string | null;
  email: string | null;
  active: boolean;
  roles: RoleCode[];
  createdAt: string;
}

export interface CreateStaffUserPayload {
  username: string;
  password: string;
  fullName: string;
  phone?: string;
  email?: string;
  role: Exclude<RoleCode, 'CUSTOMER'>;
}

export const userApi = {
  async listUsers(): Promise<AdminUser[]> {
    const { data } = await httpClient.get<AdminUser[]>('/api/admin/users');
    return data;
  },

  async createStaffUser(payload: CreateStaffUserPayload): Promise<AdminUser> {
    const { data } = await httpClient.post<AdminUser>('/api/admin/users', payload);
    return data;
  },
};
