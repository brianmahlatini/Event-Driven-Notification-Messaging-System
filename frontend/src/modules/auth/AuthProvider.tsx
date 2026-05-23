import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { api, tokenStore } from '../../lib/api';
import type { AppUser, AuthResponse, Role } from '../../types';

interface AuthContextValue {
  user: AppUser | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (fullName: string, email: string, password: string, requestedRole: Role) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<AppUser | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!tokenStore.get()) {
      setLoading(false);
      return;
    }

    api.me()
      .then(setUser)
      .catch(() => tokenStore.clear())
      .finally(() => setLoading(false));
  }, []);

  const applyAuth = (response: AuthResponse) => {
    tokenStore.set(response.token);
    setUser(response.user);
  };

  const value = useMemo<AuthContextValue>(() => ({
    user,
    loading,
    login: async (email, password) => applyAuth(await api.login({ email, password })),
    register: async (fullName, email, password, requestedRole) =>
      applyAuth(await api.register({ fullName, email, password, requestedRole })),
    logout: () => {
      tokenStore.clear();
      setUser(null);
    }
  }), [user, loading]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return context;
}
