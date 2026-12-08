import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import type { AxiosAdapter, InternalAxiosRequestConfig } from 'axios';
import { useState } from 'react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { httpClient, resetRefreshState } from '../api/httpClient';
import { AuthProvider } from './AuthProvider';
import { useAuth } from './useAuth';

function ProtectedCaller() {
  const { user, accessToken, isAuthenticated } = useAuth();
  const [result, setResult] = useState<string>('idle');

  const callProtectedEndpoint = async () => {
    try {
      const response = await httpClient.get<{ message: string }>('/api/restaurant-tables');
      setResult(response.data.message);
    } catch {
      setResult('failed');
    }
  };

  return (
    <div>
      <span data-testid="auth-status">{isAuthenticated ? 'authenticated' : 'logged-out'}</span>
      <span data-testid="auth-user">{user?.username ?? 'none'}</span>
      <span data-testid="auth-token">{accessToken ?? 'none'}</span>
      <span data-testid="api-result">{result}</span>
      <button type="button" onClick={callProtectedEndpoint}>
        Call Protected API
      </button>
    </div>
  );
}

describe('AuthProvider refresh interceptor flow', () => {
  const originalAdapter = httpClient.defaults.adapter;

  beforeEach(() => {
    localStorage.clear();
    resetRefreshState();
  });

  afterEach(() => {
    httpClient.defaults.adapter = originalAdapter;
    vi.restoreAllMocks();
  });

  it('refreshes access token once on 401 and retries original request without touching localStorage', async () => {
    let protectedCalls = 0;
    let refreshCalls = 0;

    const mockAdapter: AxiosAdapter = async (config: InternalAxiosRequestConfig) => {
      if (config.url === '/api/restaurant-tables') {
        protectedCalls += 1;
        if (config.headers.Authorization === 'Bearer expired-token') {
          return Promise.reject({
            isAxiosError: true,
            config,
            response: {
              status: 401,
              statusText: 'Unauthorized',
              headers: {},
              config,
              data: { errorCode: 'TOKEN_EXPIRED' },
            },
          });
        }
        return {
          status: 200,
          statusText: 'OK',
          headers: {},
          config,
          data: { message: 'tables-loaded' },
        };
      }

      if (config.url === '/api/auth/refresh') {
        refreshCalls += 1;
        return {
          status: 200,
          statusText: 'OK',
          headers: {},
          config,
          data: {
            accessToken: 'fresh-token',
            tokenType: 'Bearer',
            expiresInSeconds: 900,
            user: {
              id: 2,
              username: 'reception',
              fullName: 'Lễ tân',
              phone: null,
              email: 'reception@restauranthub.vn',
              roles: ['RECEPTIONIST'],
            },
          },
        };
      }

      throw new Error(`Unexpected request to ${config.url}`);
    };

    httpClient.defaults.adapter = mockAdapter;

    render(
      <AuthProvider
        skipInitialRefresh
        initialAccessToken="expired-token"
        initialUser={{
          id: 2,
          username: 'reception',
          fullName: 'Lễ tân',
          phone: null,
          email: 'reception@restauranthub.vn',
          roles: ['RECEPTIONIST'],
        }}
      >
        <ProtectedCaller />
      </AuthProvider>,
    );

    await userEvent.click(screen.getByRole('button', { name: 'Call Protected API' }));

    await waitFor(() => {
      expect(screen.getByTestId('api-result')).toHaveTextContent('tables-loaded');
    });

    expect(refreshCalls).toBe(1);
    expect(protectedCalls).toBe(2);
    expect(screen.getByTestId('auth-token')).toHaveTextContent('fresh-token');
    expect(localStorage.length).toBe(0);
  });

  it('logs out user when refresh token fails after 401', async () => {
    let refreshCalls = 0;

    const mockAdapter: AxiosAdapter = async (config: InternalAxiosRequestConfig) => {
      if (config.url === '/api/auth/refresh') {
        refreshCalls += 1;
      }
      return Promise.reject({
        isAxiosError: true,
        config,
        response: {
          status: 401,
          statusText: 'Unauthorized',
          headers: {},
          config,
          data: { errorCode: 'TOKEN_EXPIRED' },
        },
      });
    };

    httpClient.defaults.adapter = mockAdapter;

    render(
      <AuthProvider
        skipInitialRefresh
        initialAccessToken="expired-token"
        initialUser={{
          id: 2,
          username: 'reception',
          fullName: 'Lễ tân',
          phone: null,
          email: null,
          roles: ['RECEPTIONIST'],
        }}
      >
        <ProtectedCaller />
      </AuthProvider>,
    );

    await userEvent.click(screen.getByRole('button', { name: 'Call Protected API' }));

    await waitFor(() => {
      expect(screen.getByTestId('auth-status')).toHaveTextContent('logged-out');
    });

    expect(refreshCalls).toBe(1);
    expect(screen.getByTestId('api-result')).toHaveTextContent('failed');
    expect(screen.getByTestId('auth-user')).toHaveTextContent('none');
    expect(screen.getByTestId('auth-token')).toHaveTextContent('none');
  });
});
