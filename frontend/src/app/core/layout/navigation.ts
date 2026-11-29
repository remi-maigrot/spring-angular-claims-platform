import { Role } from '../auth/auth.models';

export interface NavigationItem {
  label: string;
  icon: string;
  path: string;
  exact: boolean;
}

export const NAVIGATION: Record<Role, NavigationItem[]> = {
  POLICYHOLDER: [
    {
      label: 'Mes dossiers',
      icon: 'folder_open',
      path: '/policyholder',
      exact: true,
    },
  ],
  CLAIMS_HANDLER: [
    {
      label: 'File des sinistres',
      icon: 'inbox',
      path: '/handler',
      exact: true,
    },
  ],
  ADMIN: [
    { label: 'Tableau de bord', icon: 'insights', path: '/admin', exact: true },
    { label: 'Utilisateurs', icon: 'group', path: '/admin/users', exact: false },
    { label: 'Traitements', icon: 'schedule', path: '/admin/follow-up', exact: false },
  ],
};
