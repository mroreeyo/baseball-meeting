import { createContext, type ReactNode, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { logout as sharedLogout } from './logout';
import { tokenStorage } from './tokenStorage';

interface AuthContextValue {
  accessToken: string | null;
  isAuthenticated: boolean;
  setAuthTokens: (accessToken: string, refreshToken?: string) => void;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [accessToken, setAccessToken] = useState<string | null>(() => tokenStorage.getAccessToken());

  const syncFromStorage = useCallback(() => {
    setAccessToken(tokenStorage.getAccessToken());
  }, []);

  useEffect(() => {
    window.addEventListener('auth:logout', syncFromStorage);
    window.addEventListener('auth:unauthorized', syncFromStorage);
    window.addEventListener('storage', syncFromStorage);

    return () => {
      window.removeEventListener('auth:logout', syncFromStorage);
      window.removeEventListener('auth:unauthorized', syncFromStorage);
      window.removeEventListener('storage', syncFromStorage);
    };
  }, [syncFromStorage]);

  const setAuthTokens = useCallback((nextAccessToken: string, refreshToken?: string) => {
    tokenStorage.setAuthTokens(nextAccessToken, refreshToken);
    setAccessToken(nextAccessToken);
  }, []);

  const logout = useCallback(async () => {
    await sharedLogout({ reason: 'manual' });
    setAccessToken(null);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({
      accessToken,
      isAuthenticated: Boolean(accessToken),
      setAuthTokens,
      logout,
    }),
    [accessToken, logout, setAuthTokens],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const value = useContext(AuthContext);
  if (!value) {
    throw new Error('useAuth는 AuthProvider 내부에서만 사용할 수 있습니다.');
  }
  return value;
}
