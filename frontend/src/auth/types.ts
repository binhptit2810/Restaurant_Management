export type RoleCode =
  | 'ADMIN'
  | 'RECEPTIONIST'
  | 'CHEF'
  | 'WAITER'
  | 'CASHIER'
  | 'DELIVERY_DRIVER'
  | 'CUSTOMER';

export interface UserProfile {
  id: number;
  username: string;
  fullName: string;
  phone: string | null;
  email: string | null;
  roles: RoleCode[];
}

export interface AuthTokenResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: UserProfile;
}

export interface ProblemDetailError {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  errorCode?: string;
  errors?: Record<string, string>;
}
