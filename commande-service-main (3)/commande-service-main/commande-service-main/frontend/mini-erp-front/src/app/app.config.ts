import { ApplicationConfig, provideBrowserGlobalErrorListeners, APP_INITIALIZER } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { loadingInterceptor } from './core/http.interceptor';
import { globalAuthInterceptor } from './core/global-auth.interceptor';
import { AuthService } from './core/auth.service';

import { KeycloakService } from 'keycloak-angular';

import { routes } from './app.routes';

export function initializeKeycloak(authService: AuthService) {
  return () => authService.init();
}

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(withInterceptors([
      globalAuthInterceptor,
      loadingInterceptor
    ])),
    KeycloakService,
    {
      provide: APP_INITIALIZER,
      useFactory: initializeKeycloak,
      multi: true,
      deps: [AuthService],
    }
  ]
};
