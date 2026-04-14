import { Injectable } from '@angular/core';
import {
  HttpErrorResponse,
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Observable, catchError, throwError } from 'rxjs';
import { NotificationService } from '../services/notification.service';
import { AuthService } from '../services/auth.service';

@Injectable()
export class ErrorInterceptor implements HttpInterceptor {
  constructor(
    private readonly notifications: NotificationService,
    private readonly auth: AuthService,
  ) {}

  intercept(req: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    return next.handle(req).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401) {
          this.notifications.error('Session expirée. Merci de vous reconnecter.');
          this.auth.logout();
          return throwError(() => error);
        }

        const message =
          typeof error.error === 'string'
            ? error.error
            : error.error?.message || error.message || 'Une erreur inattendue est survenue.';
        this.notifications.error(message);
        return throwError(() => error);
      }),
    );
  }
}
