package pe.edu.unamba.refindcampus.dto.request;

import jakarta.validation.constraints.NotNull;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;

public class RequestCoincidenciaEstadoPatch {

	@NotNull(message = "El estado es obligatorio")
	private EnumEstadoCoincidencia estado;

	public EnumEstadoCoincidencia getEstado() { return estado; }
	public void setEstado(EnumEstadoCoincidencia estado) { this.estado = estado; }
}
