import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { MessageService } from 'primeng/api';

import { KeycloakService } from '../services/keycloak.service';
import { iniciarSesionKeycloak } from './keycloak-login';

export const authGuard: CanActivateFn = () => {
  const keycloakService = inject(KeycloakService);
  const router = inject(Router);
  const messageService = inject(MessageService);

  if (keycloakService.isAuthenticated()) {
    return true;
  }

  iniciarSesionKeycloak(keycloakService, messageService);
  return false;
};
