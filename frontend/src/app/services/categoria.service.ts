import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../environments/environments';
import { Categoria, CategoriaCreateRequest, CategoriaPatchRequest, CategoriaUpdateRequest } from '../models/categoria.model';

@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private readonly baseUrl = `${environment.urlBase}/api/categorias`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>(this.baseUrl);
  }

  getById(id: number): Observable<Categoria> {
    return this.http.get<Categoria>(`${this.baseUrl}/${id}`);
  }

  create(request: CategoriaCreateRequest): Observable<Categoria> {
    return this.http.post<Categoria>(this.baseUrl, request);
  }

  update(id: number, request: CategoriaUpdateRequest): Observable<Categoria> {
    return this.http.put<Categoria>(`${this.baseUrl}/${id}`, request);
  }

  patch(id: number, request: CategoriaPatchRequest): Observable<Categoria> {
    return this.http.patch<Categoria>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
