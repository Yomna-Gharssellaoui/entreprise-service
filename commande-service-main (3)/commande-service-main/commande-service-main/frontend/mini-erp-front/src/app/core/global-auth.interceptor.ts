import { HttpEvent, HttpHandlerFn, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';
import { getTenantId } from './session.utils';

/**
 * Global Interceptor to handle both Authorization (JWT) and Multi-tenancy (X-Tenant-Id)
 * for all microservice communication, supporting both legacy and Keycloak.
 */
export function globalAuthInterceptor(req: HttpRequest<unknown>, next: HttpHandlerFn): Observable<HttpEvent<unknown>> {
  
  // 1. Exclude public auth endpoints or Keycloak internal calls
  if (req.url.includes('/auth/login') || req.url.includes('/auth/register') || req.url.includes('/realms/')) {
    return next(req);
  }

  // 2. Only intercept calls to our microservices (localhost)
  if (!req.url.includes('localhost')) {
    return next(req);
  }

  const auth = inject(AuthService);
  const legacyToken = localStorage.getItem('token');
  
  const keycloakToken = auth.getToken();
  const token = keycloakToken || legacyToken;
  const tenantId = String(getTenantId() || 'default');
  
  // Try to get userId from Keycloak if possible
  const user = auth.getUser();
  const userId = user?.id || String(localStorage.getItem('userId') || 'admin');
  
  const userRole = String(localStorage.getItem('userRole') || 'ADMIN');

  let h = req.headers;

  if (token && !h.has('Authorization')) {
    h = h.set('Authorization', `Bearer ${token}`);
  }
  
  // Multi-tenancy headers
  if (!h.has('X-Tenant-Id')) {
    h = h.set('X-Tenant-Id', tenantId);
  }
  if (!h.has('X-User-Id')) {
    h = h.set('X-User-Id', userId);
  }
  if (!h.has('X-User-Role')) {
    h = h.set('X-User-Role', userRole);
  }

  return next(req.clone({ headers: h }));
}
