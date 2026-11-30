import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';

import { KeycloakService } from '../services/keycloak.service';

export const authGuard: CanActivateFn = () => {
  const keycloakService = inject(KeycloakService);
  const router = inject(Router);

  if (keycloakService.isAuthenticated()) {
    return true;
  }

  keycloakService.login(window.location.href);
  return false;
};
