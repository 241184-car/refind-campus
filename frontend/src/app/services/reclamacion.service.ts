import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../environments/environments';
import {
  Reclamacion,
  ReclamacionCreateRequest,
  ReclamacionResolverRequest
} from '../models/reclamacion.model';

@Injectable({ providedIn: 'root' })
export class ReclamacionService {
  private readonly baseUrl = `${environment.urlBase}/api/reclamaciones`;

  constructor(private http: HttpClient) {}

  getAll(estado?: string | null, usuarioId?: number | null, objetoId?: number | null): Observable<Reclamacion[]> {
    let params = new HttpParams();
    if (estado) params = params.set('estado', estado);
    if (usuarioId != null) params = params.set('usuarioId', usuarioId);
    if (objetoId != null) params = params.set('objetoId', objetoId);
    return this.http.get<Reclamacion[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<Reclamacion> {
    return this.http.get<Reclamacion>(`${this.baseUrl}/${id}`);
  }

  getByUsuario(usuarioId: number): Observable<Reclamacion[]> {
    return this.http.get<Reclamacion[]>(`${this.baseUrl}/usuario/${usuarioId}`);
  }

  getByObjeto(objetoId: number): Observable<Reclamacion[]> {
    return this.http.get<Reclamacion[]>(`${this.baseUrl}/objeto/${objetoId}`);
  }

  create(request: ReclamacionCreateRequest): Observable<Reclamacion> {
    return this.http.post<Reclamacion>(this.baseUrl, request);
  }

  resolver(id: number, request: ReclamacionResolverRequest): Observable<Reclamacion> {
    return this.http.patch<Reclamacion>(`${this.baseUrl}/${id}/resolver`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
