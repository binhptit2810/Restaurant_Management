import { createContext } from 'react';
import type { LoginPayload } from '../api/authApi';
import type { RoleCode, UserProfile } from './types';

export interface AuthContextValue {
  user: UserProfile | null;
  accessToken: string | null;
  isAuthenticated: boolean;
  isBootstrapping: boolean;
  login: (payload: LoginPayload) => Promise<UserProfile>;
  logout: () => Promise<void>;
  hasAnyRole: (roles: RoleCode[]) => boolean;
}

export const AuthContext = createContext<AuthContextValue | null>(null);
