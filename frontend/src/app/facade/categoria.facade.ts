import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Categoria, CategoriaCreateRequest, CategoriaPatchRequest, CategoriaUpdateRequest } from '../models/categoria.model';
import { CategoriaService } from '../services/categoria.service';

@Injectable({ providedIn: 'root' })
export class CategoriaFacade {
  constructor(private service: CategoriaService) {}

  getAll(): Observable<Categoria[]> {
    return this.service.getAll();
  }

  getById(id: number): Observable<Categoria> {
    return this.service.getById(id);
  }

  create(request: CategoriaCreateRequest): Observable<Categoria> {
    return this.service.create(request);
  }

  update(id: number, request: CategoriaUpdateRequest): Observable<Categoria> {
    return this.service.update(id, request);
  }

  patch(id: number, request: CategoriaPatchRequest): Observable<Categoria> {
    return this.service.patch(id, request);
  }

  delete(id: number): Observable<void> {
    return this.service.delete(id);
  }
}
