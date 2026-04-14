import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';

export const teamManagementGuard = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (auth.isLoggedIn() && auth.hasRole('ADMIN', 'MANAGER', 'EMPLOYEE')) {
    return true;
  }

  if (auth.isLoggedIn()) {
    router.navigate(['/home']);
    return false;
  }

  router.navigate(['/login']);
  return false;
};
