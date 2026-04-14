import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';

// Empêche un ADMIN connecté d'accéder aux pages côté client (même via URL)
export const publicGuard = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (auth.isLoggedIn() && auth.isStaff()) {
    router.navigate([auth.isAdmin() ? '/dashboard' : '/team-management/teams']);
    return false;
  }

  return true;
};
