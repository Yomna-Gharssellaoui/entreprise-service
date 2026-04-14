import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { Role } from '../models/role.enum';
import { AuthService } from '../services/auth.service';

export const tmRoleGuard = (route: ActivatedRouteSnapshot) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const requiredRoles = route.data['roles'] as Role[] | undefined;
  if (!requiredRoles || requiredRoles.length === 0) {
    return true;
  }

  if (auth.hasRole(...requiredRoles)) {
    return true;
  }

  router.navigate(['/team-management/teams']);
  return false;
};
