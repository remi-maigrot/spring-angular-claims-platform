import { AuthSession, Role, UserProfile } from './auth.models';

export function userProfile(role: Role, overrides: Partial<UserProfile> = {}): UserProfile {
  return {
    id: 7,
    email: 'claire.dubois@example.com',
    firstName: 'Claire',
    lastName: 'Dubois',
    role,
    enabled: true,
    createdAt: '2025-10-01T08:00:00Z',
    ...overrides,
  };
}

export function session(role: Role, expiresInMs = 3_600_000): AuthSession {
  return {
    accessToken: 'header.payload.signature',
    expiresAt: new Date(Date.now() + expiresInMs).toISOString(),
    user: userProfile(role),
  };
}
