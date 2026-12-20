import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, from, of, switchMap } from 'rxjs';

import { environment } from '../environments/environments';
import { KeycloakService } from './keycloak.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const keycloakService = inject(KeycloakService);
  const url = new URL(req.url, window.location.origin);
  const api = new URL(environment.urlBase || window.location.origin);

  if (url.origin !== api.origin || !url.pathname.startsWith('/api/') || !keycloakService.isAuthenticated()) {
    return next(req);
  }

  return from(keycloakService.updateToken(30)).pipe(
    catchError(() => of(false)),
    switchMap(() => {
      const token = keycloakService.getToken();
      const authReq = token
        ? req.clone({
            setHeaders: {
              Authorization: `Bearer ${token}`
            }
          })
        : req;

      return next(authReq);
    })
  );
};
