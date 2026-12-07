import { useSyncExternalStore } from 'react';

export interface AuthUser {
  id: number;
  email: string;
  fullName: string;
  role: 'CUSTOMER' | 'ADMIN';
}

export interface AuthSession {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: AuthUser;
}

let session: AuthSession | null = null;
const listeners = new Set<() => void>();

function publish(): void {
  listeners.forEach((listener) => listener());
}

export const authStore = {
  getSnapshot: (): AuthSession | null => session,
  subscribe(listener: () => void): () => void {
    listeners.add(listener);
    return () => listeners.delete(listener);
  },
  set(value: AuthSession): void {
    session = value;
    window.sessionStorage.setItem('fashion.refreshToken', value.refreshToken);
    window.sessionStorage.setItem('fashion.user', JSON.stringify(value.user));
    publish();
  },
  updateTokens(value: Pick<AuthSession, 'accessToken' | 'refreshToken' | 'tokenType' | 'expiresIn'>): void {
    if (!session) return;
    authStore.set({ ...session, ...value });
  },
  clear(): void {
    session = null;
    window.sessionStorage.removeItem('fashion.refreshToken');
    window.sessionStorage.removeItem('fashion.user');
    publish();
  },
  refreshToken(): string | null {
    return window.sessionStorage.getItem('fashion.refreshToken');
  },
  restoreUser(): AuthUser | null {
    const raw = window.sessionStorage.getItem('fashion.user');
    if (!raw) return null;
    try {
      return JSON.parse(raw) as AuthUser;
    } catch {
      return null;
    }
  },
  restore(value: AuthSession): void {
    session = value;
    publish();
  },
};

export function useAuth(): AuthSession | null {
  return useSyncExternalStore(authStore.subscribe, authStore.getSnapshot, authStore.getSnapshot);
}
