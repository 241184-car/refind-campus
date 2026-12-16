import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../environments/environments';
import { Objeto, ObjetoCreateRequest, ObjetoFiltros, ObjetoPatchRequest, ObjetoUpdateRequest } from '../models/objeto.model';

@Injectable({ providedIn: 'root' })
export class ObjetoService {
  private readonly baseUrl = `${environment.urlBase}/api/objetos`;

  constructor(private http: HttpClient) {}

  getAll(filtros: ObjetoFiltros = {}): Observable<Objeto[]> {
    let params = new HttpParams();
    const texto = filtros.q?.trim();
    if (texto) {
      params = params.set('q', texto);
    }
    if (filtros.categoriaId != null) {
      params = params.set('categoriaId', filtros.categoriaId);
    }
    if (filtros.tipo) {
      params = params.set('tipo', filtros.tipo);
    }
    if (filtros.estado) {
      params = params.set('estado', filtros.estado);
    }
    return this.http.get<Objeto[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<Objeto> {
    return this.http.get<Objeto>(`${this.baseUrl}/${id}`);
  }

  create(request: ObjetoCreateRequest): Observable<Objeto> {
    return this.http.post<Objeto>(this.baseUrl, request);
  }

  update(id: number, request: ObjetoUpdateRequest): Observable<Objeto> {
    return this.http.put<Objeto>(`${this.baseUrl}/${id}`, request);
  }

  patch(id: number, request: ObjetoPatchRequest): Observable<Objeto> {
    return this.http.patch<Objeto>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
