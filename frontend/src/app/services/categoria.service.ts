import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';

import {
  RequestCategoriaCreate as RequestCategoriaCreateDto,
  RequestCategoriaPatch as RequestCategoriaPatchDto,
  RequestCategoriaUpdate as RequestCategoriaUpdateDto,
  ResponseCategoria as ResponseCategoriaDto
} from '../api/models';
import { CategoriasService } from '../api/services/categorias.service';
import {
  Categoria,
  CategoriaCreateRequest,
  CategoriaPatchRequest,
  CategoriaUpdateRequest
} from '../models/categoria.model';

function mapCategoria(dto: ResponseCategoriaDto): Categoria {
  return {
    id: dto.id ?? 0,
    nombre: dto.nombre ?? '',
    descripcion: dto.descripcion ?? null,
    activo: dto.activo ?? false,
    fechaCreacion: dto.fechaCreacion
  };
}

@Injectable({ providedIn: 'root' })
export class CategoriaService {
  constructor(private api: CategoriasService) {}

  getAll(): Observable<Categoria[]> {
    return this.api.listarCategorias().pipe(map((items) => items.map(mapCategoria)));
  }

  getById(id: number): Observable<Categoria> {
    return this.api.obtenerCategoria({ id }).pipe(map(mapCategoria));
  }

  create(request: CategoriaCreateRequest): Observable<Categoria> {
    return this.api
      .crearCategoria({ body: request as unknown as RequestCategoriaCreateDto })
      .pipe(map(mapCategoria));
  }

  update(id: number, request: CategoriaUpdateRequest): Observable<Categoria> {
    return this.api
      .actualizarCategoria({ id, body: request as unknown as RequestCategoriaUpdateDto })
      .pipe(map(mapCategoria));
  }

  patch(id: number, request: CategoriaPatchRequest): Observable<Categoria> {
    return this.api
      .actualizarParcialCategoria({ id, body: request as unknown as RequestCategoriaPatchDto })
      .pipe(map(mapCategoria));
  }

  delete(id: number): Observable<void> {
    return this.api.eliminarCategoria({ id });
  }
}
