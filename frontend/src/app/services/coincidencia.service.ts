import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';

import {
  RequestCoincidenciaCreate as RequestCoincidenciaCreateDto,
  RequestCoincidenciaEstadoPatch as RequestCoincidenciaEstadoPatchDto,
  RequestCoincidenciaUpdate as RequestCoincidenciaUpdateDto,
  ResponseCoincidencia as ResponseCoincidenciaDto
} from '../api/models';
import { CoincidenciasService } from '../api/services/coincidencias.service';
import {
  Coincidencia,
  CoincidenciaCreateRequest,
  CoincidenciaEstadoPatchRequest,
  CoincidenciaUpdateRequest,
  EstadoCoincidencia
} from '../models/coincidencia.model';

function mapCoincidencia(dto: ResponseCoincidenciaDto): Coincidencia {
  return {
    id: dto.id ?? 0,
    objetoPerdidoId: dto.objetoPerdidoId ?? 0,
    objetoEncontradoId: dto.objetoEncontradoId ?? 0,
    puntaje: dto.puntaje ?? 0,
    estado: (dto.estado ?? 'SUGERIDA') as EstadoCoincidencia,
    fechaDeteccion: dto.fechaDeteccion,
    fechaResolucion: dto.fechaResolucion ?? null
  };
}

@Injectable({ providedIn: 'root' })
export class CoincidenciaService {
  constructor(private api: CoincidenciasService) {}

  getAll(estado?: string | null, objetoPerdidoId?: number | null, objetoEncontradoId?: number | null): Observable<Coincidencia[]> {
    const params = {
      ...(estado ? { estado: estado as EstadoCoincidencia } : {}),
      ...(objetoPerdidoId != null ? { objetoPerdidoId } : {}),
      ...(objetoEncontradoId != null ? { objetoEncontradoId } : {})
    };
    return this.api.listarCoincidencias(params).pipe(map((items) => items.map(mapCoincidencia)));
  }

  getById(id: number): Observable<Coincidencia> {
    return this.api.obtenerCoincidencia({ id }).pipe(map(mapCoincidencia));
  }

  create(request: CoincidenciaCreateRequest): Observable<Coincidencia> {
    return this.api
      .crearCoincidencia({ body: request as unknown as RequestCoincidenciaCreateDto })
      .pipe(map(mapCoincidencia));
  }

  update(id: number, request: CoincidenciaUpdateRequest): Observable<Coincidencia> {
    return this.api
      .actualizarCoincidencia({ id, body: request as unknown as RequestCoincidenciaUpdateDto })
      .pipe(map(mapCoincidencia));
  }

  updateEstado(id: number, request: CoincidenciaEstadoPatchRequest): Observable<Coincidencia> {
    return this.api
      .actualizarEstadoCoincidencia({ id, body: request as unknown as RequestCoincidenciaEstadoPatchDto })
      .pipe(map(mapCoincidencia));
  }

  delete(id: number): Observable<void> {
    return this.api.eliminarCoincidencia({ id });
  }
}
