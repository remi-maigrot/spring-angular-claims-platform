export type Role = 'POLICYHOLDER' | 'CLAIMS_HANDLER' | 'ADMIN';

export interface UserProfile {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: Role;
  enabled: boolean;
  createdAt: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: 'Bearer';
  expiresAt: string;
  user: UserProfile;
}

export interface AuthSession {
  accessToken: string;
  expiresAt: string;
  user: UserProfile;
}

const HOME_PATHS: Record<Role, string> = {
  POLICYHOLDER: '/policyholder',
  CLAIMS_HANDLER: '/handler',
  ADMIN: '/admin',
};

export function homePathFor(role: Role): string {
  return HOME_PATHS[role];
}

export const ROLE_LABELS: Record<Role, string> = {
  POLICYHOLDER: 'Assuré',
  CLAIMS_HANDLER: 'Gestionnaire',
  ADMIN: 'Administrateur',
};
