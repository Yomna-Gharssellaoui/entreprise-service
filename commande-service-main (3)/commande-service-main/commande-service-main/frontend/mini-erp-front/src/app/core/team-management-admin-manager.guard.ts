import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';

export const teamManagementAdminManagerGuard = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.isLoggedIn()) {
    router.navigate(['/login']);
    return false;
  }

  if (auth.hasRole('ADMIN', 'MANAGER')) {
    return true;
  }

  router.navigate(['/team-management/teams']);
  return false;
};
