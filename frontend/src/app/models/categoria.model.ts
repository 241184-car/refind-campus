export interface Categoria {
  id: number;
  nombre: string;
  descripcion?: string | null;
  activo: boolean;
  fechaCreacion?: string;
}

export interface CategoriaCreateRequest {
  nombre: string;
  descripcion?: string | null;
  activo?: boolean | null;
}

export interface CategoriaUpdateRequest {
  nombre: string;
  descripcion?: string | null;
  activo: boolean;
}

export interface CategoriaPatchRequest {
  nombre?: string | null;
  descripcion?: string | null;
  activo?: boolean | null;
}
