import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import {
  Coincidencia,
  CoincidenciaCreateRequest,
  CoincidenciaEstadoPatchRequest,
  CoincidenciaUpdateRequest
} from '../models/coincidencia.model';
import { CoincidenciaService } from '../services/coincidencia.service';

@Injectable({ providedIn: 'root' })
export class CoincidenciaFacade {
  constructor(private service: CoincidenciaService) {}

  getAll(estado?: string | null, objetoPerdidoId?: number | null, objetoEncontradoId?: number | null): Observable<Coincidencia[]> {
    return this.service.getAll(estado, objetoPerdidoId, objetoEncontradoId);
  }

  getById(id: number): Observable<Coincidencia> {
    return this.service.getById(id);
  }

  create(request: CoincidenciaCreateRequest): Observable<Coincidencia> {
    return this.service.create(request);
  }

  update(id: number, request: CoincidenciaUpdateRequest): Observable<Coincidencia> {
    return this.service.update(id, request);
  }

  updateEstado(id: number, request: CoincidenciaEstadoPatchRequest): Observable<Coincidencia> {
    return this.service.updateEstado(id, request);
  }

  delete(id: number): Observable<void> {
    return this.service.delete(id);
  }
}
