import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';

import {
  RequestReclamacionCreate as RequestReclamacionCreateDto,
  RequestReclamacionResolver as RequestReclamacionResolverDto,
  ResponseReclamacion as ResponseReclamacionDto
} from '../api/models';
import { ReclamacionesService } from '../api/services/reclamaciones.service';
import {
  EstadoReclamacion,
  Reclamacion,
  ReclamacionCreateRequest,
  ReclamacionResolverRequest
} from '../models/reclamacion.model';

function mapReclamacion(dto: ResponseReclamacionDto): Reclamacion {
  return {
    id: dto.id ?? 0,
    objetoId: dto.objetoId ?? 0,
    usuarioId: dto.usuarioId ?? 0,
    mensaje: dto.mensaje ?? '',
    estado: (dto.estado ?? 'PENDIENTE') as EstadoReclamacion,
    fechaReclamacion: dto.fechaReclamacion,
    fechaResolucion: dto.fechaResolucion ?? null,
    observacionResolucion: dto.observacionResolucion ?? null
  };
}

@Injectable({ providedIn: 'root' })
export class ReclamacionService {
  constructor(private api: ReclamacionesService) {}

  getAll(estado?: string | null, usuarioId?: number | null, objetoId?: number | null): Observable<Reclamacion[]> {
    const params = {
      ...(estado ? { estado: estado as EstadoReclamacion } : {}),
      ...(usuarioId != null ? { usuarioId } : {}),
      ...(objetoId != null ? { objetoId } : {})
    };
    return this.api.listarReclamaciones(params).pipe(map((items) => items.map(mapReclamacion)));
  }

  getById(id: number): Observable<Reclamacion> {
    return this.api.obtenerReclamacion({ id }).pipe(map(mapReclamacion));
  }

  getByUsuario(usuarioId: number): Observable<Reclamacion[]> {
    return this.api
      .listarReclamacionesPorUsuario({ usuarioId })
      .pipe(map((items) => items.map(mapReclamacion)));
  }

  getByObjeto(objetoId: number): Observable<Reclamacion[]> {
    return this.api
      .listarReclamacionesPorObjeto({ objetoId })
      .pipe(map((items) => items.map(mapReclamacion)));
  }

  create(request: ReclamacionCreateRequest): Observable<Reclamacion> {
    return this.api
      .crearReclamacion({ body: request as unknown as RequestReclamacionCreateDto })
      .pipe(map(mapReclamacion));
  }

  resolver(id: number, request: ReclamacionResolverRequest): Observable<Reclamacion> {
    return this.api
      .resolverReclamacion({ id, body: request as unknown as RequestReclamacionResolverDto })
      .pipe(map(mapReclamacion));
  }

  delete(id: number): Observable<void> {
    return this.api.eliminarReclamacion({ id });
  }
}
