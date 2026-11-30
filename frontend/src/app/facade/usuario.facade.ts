import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import {
  Usuario,
  UsuarioCreateRequest,
  UsuarioEstadoPatchRequest,
  UsuarioPerfilUpdateRequest,
  UsuarioRolPatchRequest
} from '../models/usuario.model';
import { UsuarioService } from '../services/usuario.service';

@Injectable({ providedIn: 'root' })
export class UsuarioFacade {
  constructor(private service: UsuarioService) {}

  getAll(rol?: string | null, estado?: string | null): Observable<Usuario[]> {
    return this.service.getAll(rol, estado);
  }

  getById(id: number): Observable<Usuario> {
    return this.service.getById(id);
  }

  getByKeycloakId(keycloakId: string): Observable<Usuario> {
    return this.service.getByKeycloakId(keycloakId);
  }

  getMe(): Observable<Usuario> {
    return this.service.getMe();
  }

  create(request: UsuarioCreateRequest): Observable<Usuario> {
    return this.service.create(request);
  }

  updateProfile(id: number, request: UsuarioPerfilUpdateRequest): Observable<Usuario> {
    return this.service.updateProfile(id, request);
  }

  updateEstado(id: number, request: UsuarioEstadoPatchRequest): Observable<Usuario> {
    return this.service.updateEstado(id, request);
  }

  updateRol(id: number, request: UsuarioRolPatchRequest): Observable<Usuario> {
    return this.service.updateRol(id, request);
  }

  delete(id: number): Observable<void> {
    return this.service.delete(id);
  }
}
