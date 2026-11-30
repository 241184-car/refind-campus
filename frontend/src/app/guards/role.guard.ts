import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';

import { KeycloakService } from '../services/keycloak.service';

export function roleGuard(...roles: string[]): CanActivateFn {
  return () => {
    const keycloakService = inject(KeycloakService);
    const router = inject(Router);

    if (!keycloakService.isAuthenticated()) {
      keycloakService.login(window.location.href);
      return false;
    }

    if (roles.some((role) => keycloakService.hasRole(role))) {
      return true;
    }

    return router.createUrlTree(['/']);
  };
}
