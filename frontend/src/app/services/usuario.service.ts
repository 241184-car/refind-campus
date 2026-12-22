import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';

import {
  RequestUsuarioCreate as RequestUsuarioCreateDto,
  RequestUsuarioEstadoPatch as RequestUsuarioEstadoPatchDto,
  RequestUsuarioPerfilUpdate as RequestUsuarioPerfilUpdateDto,
  ResponseUsuario as ResponseUsuarioDto
} from '../api/models';
import { UsuariosService } from '../api/services/usuarios.service';
import {
  EstadoUsuario,
  RolUsuario,
  Usuario,
  UsuarioCreateRequest,
  UsuarioEstadoPatchRequest,
  UsuarioPerfilUpdateRequest
} from '../models/usuario.model';

function mapUsuario(dto: ResponseUsuarioDto): Usuario {
  return {
    id: dto.id ?? 0,
    keycloakId: dto.keycloakId ?? '',
    nombre: dto.nombre ?? '',
    apellido: dto.apellido ?? '',
    email: dto.email ?? '',
    telefono: dto.telefono ?? null,
    rol: (dto.rol ?? 'ESTUDIANTE') as RolUsuario,
    estado: (dto.estado ?? 'ACTIVO') as EstadoUsuario,
    fechaRegistro: dto.fechaRegistro,
    fechaActualizacion: dto.fechaActualizacion
  };
}

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  constructor(private api: UsuariosService) {}

  getAll(rol?: string | null, estado?: string | null): Observable<Usuario[]> {
    const params = {
      ...(rol ? { rol: rol as RolUsuario } : {}),
      ...(estado ? { estado: estado as EstadoUsuario } : {})
    };
    return this.api.listarUsuarios(params).pipe(map((items) => items.map(mapUsuario)));
  }

  getById(id: number): Observable<Usuario> {
    return this.api.obtenerUsuario({ id }).pipe(map(mapUsuario));
  }

  getByKeycloakId(keycloakId: string): Observable<Usuario> {
    return this.api.obtenerUsuarioPorKeycloak({ keycloakId }).pipe(map(mapUsuario));
  }

  getMe(): Observable<Usuario> {
    return this.api.obtenerMiPerfil().pipe(map(mapUsuario));
  }

  create(request: UsuarioCreateRequest): Observable<Usuario> {
    return this.api
      .crearUsuario({ body: request as unknown as RequestUsuarioCreateDto })
      .pipe(map(mapUsuario));
  }

  updateProfile(id: number, request: UsuarioPerfilUpdateRequest): Observable<Usuario> {
    return this.api
      .actualizarPerfilUsuario({ id, body: request as unknown as RequestUsuarioPerfilUpdateDto })
      .pipe(map(mapUsuario));
  }

  updateEstado(id: number, request: UsuarioEstadoPatchRequest): Observable<Usuario> {
    return this.api
      .actualizarEstadoUsuario({ id, body: request as unknown as RequestUsuarioEstadoPatchDto })
      .pipe(map(mapUsuario));
  }

  delete(id: number): Observable<void> {
    return this.api.eliminarUsuario({ id });
  }
}
