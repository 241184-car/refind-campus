import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../environments/environments';
import {
  Coincidencia,
  CoincidenciaCreateRequest,
  CoincidenciaEstadoPatchRequest,
  CoincidenciaUpdateRequest
} from '../models/coincidencia.model';

@Injectable({ providedIn: 'root' })
export class CoincidenciaService {
  private readonly baseUrl = `${environment.urlBase}/api/coincidencias`;

  constructor(private http: HttpClient) {}

  getAll(estado?: string | null, objetoPerdidoId?: number | null, objetoEncontradoId?: number | null): Observable<Coincidencia[]> {
    let params = new HttpParams();
    if (estado) params = params.set('estado', estado);
    if (objetoPerdidoId != null) params = params.set('objetoPerdidoId', objetoPerdidoId);
    if (objetoEncontradoId != null) params = params.set('objetoEncontradoId', objetoEncontradoId);
    return this.http.get<Coincidencia[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<Coincidencia> {
    return this.http.get<Coincidencia>(`${this.baseUrl}/${id}`);
  }

  create(request: CoincidenciaCreateRequest): Observable<Coincidencia> {
    return this.http.post<Coincidencia>(this.baseUrl, request);
  }

  update(id: number, request: CoincidenciaUpdateRequest): Observable<Coincidencia> {
    return this.http.put<Coincidencia>(`${this.baseUrl}/${id}`, request);
  }

  updateEstado(id: number, request: CoincidenciaEstadoPatchRequest): Observable<Coincidencia> {
    return this.http.patch<Coincidencia>(`${this.baseUrl}/${id}/estado`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
