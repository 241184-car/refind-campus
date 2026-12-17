import { Injectable } from '@angular/core';
import { Observable, catchError, map, of } from 'rxjs';

import { UsuarioFacade } from '../facade/usuario.facade';
import { Usuario } from '../models/usuario.model';
import { KeycloakService } from '../security/keycloak.service';

@Injectable({ providedIn: 'root' })
export class ObjetoPermisosService {
  constructor(
    private keycloakService: KeycloakService,
    private usuarioFacade: UsuarioFacade
  ) {}

  esAdministrador(): boolean {
    return this.keycloakService.hasRole('ADMIN');
  }

  getUsuarioActual(): Observable<Usuario | null> {
    if (!this.keycloakService.isAuthenticated()) {
      return of(null);
    }

    return this.usuarioFacade.getMe().pipe(catchError(() => of(null)));
  }

  puedeGestionarCon(usuarioIdPropietario: number, usuarioActual: Usuario | null): boolean {
    if (!this.keycloakService.isAuthenticated()) {
      return false;
    }

    return this.esAdministrador() || usuarioActual?.id === usuarioIdPropietario;
  }

  puedeGestionar(usuarioIdPropietario: number): Observable<boolean> {
    if (!this.keycloakService.isAuthenticated()) {
      return of(false);
    }

    if (this.esAdministrador()) {
      return of(true);
    }

    return this.getUsuarioActual().pipe(
      map((usuarioActual) => this.puedeGestionarCon(usuarioIdPropietario, usuarioActual))
    );
  }
}
