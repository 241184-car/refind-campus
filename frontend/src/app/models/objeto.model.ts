export type TipoObjeto = 'PERDIDO' | 'ENCONTRADO';
export type EstadoObjeto = 'REGISTRADO' | 'EN_REVISION' | 'COINCIDENCIA' | 'RECLAMADO' | 'CERRADO';

export interface Objeto {
  id: number;
  titulo: string;
  descripcion: string;
  tipo: TipoObjeto;
  categoriaId: number;
  usuarioId: number;
  fechaEvento: string;
  lugar: string;
  estado: EstadoObjeto;
  imagenUrl?: string | null;
  fechaRegistro?: string;
  fechaActualizacion?: string;
}

export interface ObjetoCreateRequest {
  titulo: string;
  descripcion: string;
  tipo: TipoObjeto;
  categoriaId: number;
  usuarioId: number;
  fechaEvento: string;
  lugar: string;
  estado?: EstadoObjeto | null;
  imagenUrl?: string | null;
}

export interface ObjetoUpdateRequest {
  titulo: string;
  descripcion: string;
  tipo: TipoObjeto;
  categoriaId: number;
  usuarioId: number;
  fechaEvento: string;
  lugar: string;
  estado: EstadoObjeto;
  imagenUrl?: string | null;
}

export interface ObjetoPatchRequest {
  titulo?: string | null;
  descripcion?: string | null;
  tipo?: TipoObjeto | null;
  categoriaId?: number | null;
  usuarioId?: number | null;
  fechaEvento?: string | null;
  lugar?: string | null;
  estado?: EstadoObjeto | null;
  imagenUrl?: string | null;
}

export interface ObjetoFiltros {
  categoriaId?: number | null;
  tipo?: TipoObjeto | null;
  estado?: EstadoObjeto | null;
}
