import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivate, Router, UrlTree } from '@angular/router';
import { Role } from '../models/role.enum';
import { AuthService } from '../services/auth.service';

@Injectable({ providedIn: 'root' })
export class RoleGuard implements CanActivate {
  constructor(private readonly auth: AuthService, private readonly router: Router) {}

  canActivate(route: ActivatedRouteSnapshot): boolean | UrlTree {
    const requiredRoles = route.data['roles'] as Role[] | undefined;
    if (!requiredRoles || requiredRoles.length === 0) {
      return true;
    }

    return this.auth.hasRole(...requiredRoles)
      ? true
      : this.router.parseUrl('/dashboard');
  }
}
