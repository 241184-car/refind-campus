import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../environments/environments';
import {
  Usuario,
  UsuarioCreateRequest,
  UsuarioEstadoPatchRequest,
  UsuarioPerfilUpdateRequest,
  UsuarioRolPatchRequest
} from '../models/usuario.model';

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly baseUrl = `${environment.urlBase}/api/usuarios`;

  constructor(private http: HttpClient) {}

  getAll(rol?: string | null, estado?: string | null): Observable<Usuario[]> {
    let params = new HttpParams();
    if (rol) params = params.set('rol', rol);
    if (estado) params = params.set('estado', estado);
    return this.http.get<Usuario[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.baseUrl}/${id}`);
  }

  getByKeycloakId(keycloakId: string): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.baseUrl}/keycloak/${encodeURIComponent(keycloakId)}`);
  }

  getMe(): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.baseUrl}/me`);
  }

  create(request: UsuarioCreateRequest): Observable<Usuario> {
    return this.http.post<Usuario>(this.baseUrl, request);
  }

  updateProfile(id: number, request: UsuarioPerfilUpdateRequest): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.baseUrl}/${id}/perfil`, request);
  }

  updateEstado(id: number, request: UsuarioEstadoPatchRequest): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.baseUrl}/${id}/estado`, request);
  }

  updateRol(id: number, request: UsuarioRolPatchRequest): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.baseUrl}/${id}/rol`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
