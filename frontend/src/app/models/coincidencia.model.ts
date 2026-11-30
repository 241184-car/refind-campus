export type EstadoCoincidencia = 'SUGERIDA' | 'CONFIRMADA' | 'RECHAZADA';

export interface Coincidencia {
  id: number;
  objetoPerdidoId: number;
  objetoEncontradoId: number;
  puntaje: number;
  estado: EstadoCoincidencia;
  fechaDeteccion?: string;
  fechaResolucion?: string | null;
}

export interface CoincidenciaCreateRequest {
  objetoPerdidoId: number;
  objetoEncontradoId: number;
  puntaje?: number | null;
}

export interface CoincidenciaUpdateRequest {
  puntaje?: number | null;
  estado: EstadoCoincidencia;
}

export interface CoincidenciaEstadoPatchRequest {
  estado: EstadoCoincidencia;
}
