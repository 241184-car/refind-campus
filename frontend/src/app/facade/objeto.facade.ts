import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Objeto, ObjetoCreateRequest, ObjetoFiltros, ObjetoPatchRequest, ObjetoUpdateRequest } from '../models/objeto.model';
import { ObjetoService } from '../services/objeto.service';

@Injectable({ providedIn: 'root' })
export class ObjetoFacade {
  constructor(private service: ObjetoService) {}

  getAll(filtros: ObjetoFiltros = {}): Observable<Objeto[]> {
    return this.service.getAll(filtros);
  }

  getById(id: number): Observable<Objeto> {
    return this.service.getById(id);
  }

  create(request: ObjetoCreateRequest): Observable<Objeto> {
    return this.service.create(request);
  }

  update(id: number, request: ObjetoUpdateRequest): Observable<Objeto> {
    return this.service.update(id, request);
  }

  patch(id: number, request: ObjetoPatchRequest): Observable<Objeto> {
    return this.service.patch(id, request);
  }

  delete(id: number): Observable<void> {
    return this.service.delete(id);
  }
}
