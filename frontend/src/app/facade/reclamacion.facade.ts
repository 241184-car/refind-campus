import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import {
  Reclamacion,
  ReclamacionCreateRequest,
  ReclamacionResolverRequest
} from '../models/reclamacion.model';
import { ReclamacionService } from '../services/reclamacion.service';

@Injectable({ providedIn: 'root' })
export class ReclamacionFacade {
  constructor(private service: ReclamacionService) {}

  getAll(estado?: string | null, usuarioId?: number | null, objetoId?: number | null): Observable<Reclamacion[]> {
    return this.service.getAll(estado, usuarioId, objetoId);
  }

  getById(id: number): Observable<Reclamacion> {
    return this.service.getById(id);
  }

  getByUsuario(usuarioId: number): Observable<Reclamacion[]> {
    return this.service.getByUsuario(usuarioId);
  }

  getByObjeto(objetoId: number): Observable<Reclamacion[]> {
    return this.service.getByObjeto(objetoId);
  }

  create(request: ReclamacionCreateRequest): Observable<Reclamacion> {
    return this.service.create(request);
  }

  resolver(id: number, request: ReclamacionResolverRequest): Observable<Reclamacion> {
    return this.service.resolver(id, request);
  }

  delete(id: number): Observable<void> {
    return this.service.delete(id);
  }
}
