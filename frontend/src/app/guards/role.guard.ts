import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { MessageService } from 'primeng/api';

import { KeycloakService } from '../services/keycloak.service';
import { iniciarSesionKeycloak } from './keycloak-login';

export function roleGuard(...roles: string[]): CanActivateFn {
  return () => {
    const keycloakService = inject(KeycloakService);
    const router = inject(Router);
    const messageService = inject(MessageService);

    if (!keycloakService.isAuthenticated()) {
      iniciarSesionKeycloak(keycloakService, messageService);
      return false;
    }

    if (roles.some((role) => keycloakService.hasRole(role))) {
      return true;
    }

    return router.createUrlTree(['/']);
  };
}
