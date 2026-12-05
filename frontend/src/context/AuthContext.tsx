import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { apiFetch, clearStoredToken, getStoredToken, setStoredToken } from '../api/client';
import { UserProfile } from '../types/erp';

interface AuthContextValue {
  user: UserProfile | null;
  loading: boolean;
  loginWithToken: (token: string) => Promise<UserProfile>;
  logout: () => void;
  refreshProfile: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState<boolean>(true);

  const fetchProfile = useCallback(async (): Promise<UserProfile> => {
    const profile = await apiFetch<UserProfile>('/api/auth/me');
    setUser(profile);
    return profile;
  }, []);

  useEffect(() => {
    const token = getStoredToken();
    if (!token) {
      setLoading(false);
      return;
    }
    fetchProfile()
      .catch(() => {
        clearStoredToken();
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, [fetchProfile]);

  const loginWithToken = useCallback(
    async (token: string): Promise<UserProfile> => {
      setStoredToken(token);
      setLoading(true);
      try {
        return await fetchProfile();
      } catch (err) {
        clearStoredToken();
        setUser(null);
        throw err;
      } finally {
        setLoading(false);
      }
    },
    [fetchProfile]
  );

  const logout = useCallback(() => {
    clearStoredToken();
    setUser(null);
  }, []);

  const refreshProfile = useCallback(async () => {
    await fetchProfile();
  }, [fetchProfile]);

  return (
    <AuthContext.Provider value={{ user, loading, loginWithToken, logout, refreshProfile }}>
      {children}
    </AuthContext.Provider>
  );
};

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return ctx;
}
