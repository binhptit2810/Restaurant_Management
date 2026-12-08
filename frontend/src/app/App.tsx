import { BrowserRouter } from 'react-router-dom';
import { AppProviders } from './providers';
import { AppRouter } from './router';

interface AppProps {
  skipInitialRefresh?: boolean;
}

export function App({ skipInitialRefresh = false }: AppProps) {
  return (
    <BrowserRouter>
      <AppProviders skipInitialRefresh={skipInitialRefresh}>
        <AppRouter />
      </AppProviders>
    </BrowserRouter>
  );
}
