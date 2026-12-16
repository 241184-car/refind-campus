import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { MessageService } from 'primeng/api';
import { catchError, map, of, switchMap } from 'rxjs';

import { ObjetoFacade } from '../facade/objeto.facade';
import { KeycloakService } from '../services/keycloak.service';
import { ObjetoPermisosService } from '../services/objeto-permisos.service';
import { iniciarSesionKeycloak } from './keycloak-login';

export const objetoEdicionGuard: CanActivateFn = (route) => {
  const keycloakService = inject(KeycloakService);
  const objetoFacade = inject(ObjetoFacade);
  const permisos = inject(ObjetoPermisosService);
  const router = inject(Router);
  const messageService = inject(MessageService);

  if (!keycloakService.isAuthenticated()) {
    iniciarSesionKeycloak(keycloakService, messageService);
    return false;
  }

  const id = Number(route.paramMap.get('id'));
  if (!Number.isInteger(id) || id <= 0) {
    return router.createUrlTree(['/objetos']);
  }

  const denegar = (detalle: string) => {
    messageService.add({
      severity: 'error',
      summary: 'Acceso denegado',
      detail: detalle
    });
    return router.createUrlTree(['/objetos', id]);
  };

  return objetoFacade.getById(id).pipe(
    switchMap((objeto) => permisos.puedeGestionar(objeto.usuarioId)),
    map((permitido) =>
      permitido ? true : denegar('No tiene permisos para editar este objeto.')
    ),
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse && error.status === 404) {
        messageService.add({
          severity: 'warn',
          summary: 'No encontrado',
          detail: 'El objeto solicitado no existe.'
        });
        return of(router.createUrlTree(['/objetos']));
      }

      return of(denegar('No se pudo verificar el permiso para editar este objeto.'));
    })
  );
};
