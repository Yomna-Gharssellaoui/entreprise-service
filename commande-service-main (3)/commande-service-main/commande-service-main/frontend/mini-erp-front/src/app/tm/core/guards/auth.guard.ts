import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService as CoreAuthService } from '../../../core/auth.service';

export const tmAuthGuard = () => {
  const auth = inject(CoreAuthService);
  const router = inject(Router);

  if (auth.isLoggedIn()) {
    return true;
  }

  router.navigate(['/login']);
  return false;
};
