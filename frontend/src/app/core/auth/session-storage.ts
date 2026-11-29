import { AuthSession } from './auth.models';

const STORAGE_KEY = 'claims.session';

// sessionStorage rather than localStorage: the token dies with the tab, which limits the window
// of exposure on shared workstations. An HttpOnly cookie would also protect it from XSS but
// requires CSRF handling; see the README for this trade-off.
export function readStoredSession(now: Date = new Date()): AuthSession | null {
  const raw = sessionStorage.getItem(STORAGE_KEY);
  if (!raw) {
    return null;
  }
  try {
    const session = JSON.parse(raw) as AuthSession;
    return new Date(session.expiresAt) > now ? session : null;
  } catch {
    return null;
  }
}

export function storeSession(session: AuthSession): void {
  sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
}

export function clearStoredSession(): void {
  sessionStorage.removeItem(STORAGE_KEY);
}
