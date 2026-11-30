export type RolUsuario = 'ESTUDIANTE' | 'ADMIN';
export type EstadoUsuario = 'ACTIVO' | 'INACTIVO' | 'BLOQUEADO';

export interface Usuario {
  id: number;
  keycloakId: string;
  nombre: string;
  apellido: string;
  email: string;
  telefono?: string | null;
  rol: RolUsuario;
  estado: EstadoUsuario;
  fechaRegistro?: string;
  fechaActualizacion?: string;
}

export interface UsuarioCreateRequest {
  keycloakId: string;
  nombre: string;
  apellido: string;
  email: string;
  telefono?: string | null;
}

export interface UsuarioPerfilUpdateRequest {
  nombre: string;
  apellido: string;
  email: string;
  telefono?: string | null;
}

export interface UsuarioEstadoPatchRequest {
  estado: EstadoUsuario;
}

export interface UsuarioRolPatchRequest {
  rol: RolUsuario;
}
