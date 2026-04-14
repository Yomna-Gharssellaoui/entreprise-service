import { HttpEvent, HttpHandlerFn, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';
import { USER_API } from './api';

export function userAuthInterceptor(req: HttpRequest<unknown>, next: HttpHandlerFn): Observable<HttpEvent<unknown>> {
  // Only attach token for user-service API calls.
  if (!req.url.startsWith(USER_API)) {
    return next(req);
  }

  // Never attach token to login/register calls.
  // These endpoints are public and some setups can mis-handle stale Authorization headers.
  if (
    req.url === `${USER_API}/auth/login` ||
    req.url === `${USER_API}/auth/register` ||
    req.url.startsWith(`${USER_API}/auth/login?`) ||
    req.url.startsWith(`${USER_API}/auth/register?`)
  ) {
    return next(req);
  }

  // Do not override an existing Authorization header.
  if (req.headers.has('Authorization')) {
    return next(req);
  }

  const token = localStorage.getItem('token');
  if (!token) {
    return next(req);
  }

  return next(
    req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`,
      },
    }),
  );
}
