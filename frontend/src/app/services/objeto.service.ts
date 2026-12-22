import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';

import {
  ResponseObjeto as ResponseObjetoDto,
  RequestObjetoCreate as RequestObjetoCreateDto,
  RequestObjetoPatch as RequestObjetoPatchDto,
  RequestObjetoUpdate as RequestObjetoUpdateDto
} from '../api/models';
import { ObjetosService } from '../api/services/objetos.service';
import {
  EstadoObjeto,
  Objeto,
  ObjetoCreateRequest,
  ObjetoFiltros,
  ObjetoPatchRequest,
  ObjetoUpdateRequest,
  TipoObjeto
} from '../models/objeto.model';

function mapObjeto(dto: ResponseObjetoDto): Objeto {
  return {
    id: dto.id ?? 0,
    titulo: dto.titulo ?? '',
    descripcion: dto.descripcion ?? '',
    tipo: (dto.tipo ?? 'PERDIDO') as TipoObjeto,
    categoriaId: dto.categoriaId ?? 0,
    usuarioId: dto.usuarioId ?? 0,
    fechaEvento: dto.fechaEvento ?? '',
    lugar: dto.lugar ?? '',
    estado: (dto.estado ?? 'REGISTRADO') as EstadoObjeto,
    imagenUrl: dto.imagenUrl ?? null,
    fechaRegistro: dto.fechaRegistro,
    fechaActualizacion: dto.fechaActualizacion
  };
}

@Injectable({ providedIn: 'root' })
export class ObjetoService {
  constructor(private api: ObjetosService) {}

  getAll(filtros: ObjetoFiltros = {}): Observable<Objeto[]> {
    const texto = filtros.q?.trim();
    const params = {
      ...(filtros.categoriaId != null ? { categoriaId: filtros.categoriaId } : {}),
      ...(filtros.tipo ? { tipo: filtros.tipo } : {}),
      ...(filtros.estado ? { estado: filtros.estado } : {}),
      ...(texto ? { q: texto } : {})
    };
    return this.api.listarObjetos(params).pipe(map((items) => items.map(mapObjeto)));
  }

  getById(id: number): Observable<Objeto> {
    return this.api.obtenerObjeto({ id }).pipe(map(mapObjeto));
  }

  create(request: ObjetoCreateRequest): Observable<Objeto> {
    return this.api
      .crearObjeto({ body: request as unknown as RequestObjetoCreateDto })
      .pipe(map(mapObjeto));
  }

  update(id: number, request: ObjetoUpdateRequest): Observable<Objeto> {
    return this.api
      .actualizarObjeto({ id, body: request as unknown as RequestObjetoUpdateDto })
      .pipe(map(mapObjeto));
  }

  patch(id: number, request: ObjetoPatchRequest): Observable<Objeto> {
    return this.api
      .actualizarParcialObjeto({ id, body: request as unknown as RequestObjetoPatchDto })
      .pipe(map(mapObjeto));
  }

  delete(id: number): Observable<void> {
    return this.api.eliminarObjeto({ id });
  }
}
