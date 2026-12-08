import {
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
  type ReactNode,
} from 'react';
import { authApi, type LoginPayload } from '../api/authApi';
import { configureAuthInterceptors, resetRefreshState } from '../api/httpClient';
import { AuthContext, type AuthContextValue } from './AuthContext';
import type { RoleCode, UserProfile } from './types';

interface AuthProviderProps {
  children: ReactNode;
  initialAccessToken?: string | null;
  initialUser?: UserProfile | null;
  skipInitialRefresh?: boolean;
}

export function AuthProvider({
  children,
  initialAccessToken = null,
  initialUser = null,
  skipInitialRefresh = false,
}: AuthProviderProps) {
  // Access token is kept strictly in memory state (never localStorage)
  const [accessToken, setAccessToken] = useState<string | null>(initialAccessToken);
  const [user, setUser] = useState<UserProfile | null>(initialUser);
  const [isBootstrapping, setIsBootstrapping] = useState<boolean>(
    !skipInitialRefresh && initialUser === null,
  );

  const accessTokenRef = useRef<string | null>(initialAccessToken);
  accessTokenRef.current = accessToken;

  const clearSession = useCallback(() => {
    accessTokenRef.current = null;
    setAccessToken(null);
    setUser(null);
  }, []);

  const refreshAccessToken = useCallback(async (): Promise<string | null> => {
    try {
      const response = await authApi.refresh();
      accessTokenRef.current = response.accessToken;
      setAccessToken(response.accessToken);
      setUser(response.user);
      return response.accessToken;
    } catch {
      return null;
    }
  }, []);

  useEffect(() => {
    configureAuthInterceptors({
      getAccessToken: () => accessTokenRef.current,
      refreshAccessToken,
      onAuthFailure: clearSession,
    });
    return () => {
      resetRefreshState();
    };
  }, [clearSession, refreshAccessToken]);

  useEffect(() => {
    if (skipInitialRefresh || initialUser !== null) {
      return;
    }
    let active = true;
    void refreshAccessToken().finally(() => {
      if (active) {
        setIsBootstrapping(false);
      }
    });
    return () => {
      active = false;
    };
  }, [initialUser, refreshAccessToken, skipInitialRefresh]);

  const login = useCallback(async (payload: LoginPayload): Promise<UserProfile> => {
    const response = await authApi.login(payload);
    accessTokenRef.current = response.accessToken;
    setAccessToken(response.accessToken);
    setUser(response.user);
    return response.user;
  }, []);

  const logout = useCallback(async (): Promise<void> => {
    try {
      await authApi.logout();
    } finally {
      clearSession();
    }
  }, [clearSession]);

  const hasAnyRole = useCallback(
    (allowedRoles: RoleCode[]): boolean => {
      if (!user) {
        return false;
      }
      return allowedRoles.some((role) => user.roles.includes(role));
    },
    [user],
  );

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      accessToken,
      isAuthenticated: Boolean(user && accessToken),
      isBootstrapping,
      login,
      logout,
      hasAnyRole,
    }),
    [accessToken, hasAnyRole, isBootstrapping, login, logout, user],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
