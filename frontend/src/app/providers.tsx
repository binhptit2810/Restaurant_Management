import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { useState, type ReactNode } from 'react';
import { AuthProvider } from '../auth/AuthProvider';

interface AppProvidersProps {
  children: ReactNode;
  skipInitialRefresh?: boolean;
}

export function AppProviders({ children, skipInitialRefresh = false }: AppProvidersProps) {
  const [queryClient] = useState(
    () =>
      new QueryClient({
        defaultOptions: {
          queries: {
            retry: 1,
            staleTime: 30_000,
            refetchOnWindowFocus: false,
          },
        },
      }),
  );

  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider skipInitialRefresh={skipInitialRefresh}>{children}</AuthProvider>
    </QueryClientProvider>
  );
}
