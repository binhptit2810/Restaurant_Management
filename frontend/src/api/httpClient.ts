import axios, { AxiosError, type InternalAxiosRequestConfig } from 'axios';

interface RetryableRequestConfig extends InternalAxiosRequestConfig {
  _retry?: boolean;
}

export interface AuthInterceptorHandlers {
  getAccessToken: () => string | null;
  refreshAccessToken: () => Promise<string | null>;
  onAuthFailure: () => void;
}

const baseURL = import.meta.env.VITE_API_BASE_URL || '';

export const httpClient = axios.create({
  baseURL,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
});

let handlers: AuthInterceptorHandlers | null = null;
let refreshPromise: Promise<string | null> | null = null;

export function configureAuthInterceptors(nextHandlers: AuthInterceptorHandlers): void {
  handlers = nextHandlers;
}

export function resetRefreshState(): void {
  refreshPromise = null;
}

httpClient.interceptors.request.use((config) => {
  const token = handlers?.getAccessToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

httpClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config as RetryableRequestConfig | undefined;
    const status = error.response?.status;
    const url = originalRequest?.url ?? '';

    const isAuthEndpoint =
      url.includes('/api/auth/login') ||
      url.includes('/api/auth/refresh') ||
      url.includes('/api/auth/register') ||
      url.includes('/api/auth/logout');

    if (status === 401 && originalRequest && !originalRequest._retry && !isAuthEndpoint && handlers) {
      originalRequest._retry = true;
      try {
        if (!refreshPromise) {
          refreshPromise = handlers.refreshAccessToken().finally(() => {
            refreshPromise = null;
          });
        }
        const newToken = await refreshPromise;
        if (newToken) {
          originalRequest.headers.Authorization = `Bearer ${newToken}`;
          return httpClient(originalRequest);
        }
      } catch {
        // Fall through to logout handler
      }
      handlers.onAuthFailure();
    }

    return Promise.reject(error);
  },
);
