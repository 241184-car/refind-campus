export type EstadoReclamacion = 'PENDIENTE' | 'APROBADA' | 'RECHAZADA';

export interface Reclamacion {
  id: number;
  objetoId: number;
  usuarioId: number;
  mensaje: string;
  estado: EstadoReclamacion;
  fechaReclamacion?: string;
  fechaResolucion?: string | null;
  observacionResolucion?: string | null;
}

export interface ReclamacionCreateRequest {
  objetoId: number;
  usuarioId: number;
  mensaje: string;
}

export interface ReclamacionResolverRequest {
  estado: 'APROBADA' | 'RECHAZADA';
  observacionResolucion?: string | null;
}
