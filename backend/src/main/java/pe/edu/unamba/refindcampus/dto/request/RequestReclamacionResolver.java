package pe.edu.unamba.refindcampus.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

public class RequestReclamacionResolver {

	@NotNull(message = "El estado de resolucion es obligatorio")
	private EnumEstadoReclamacion estado;

	@Size(max = 500, message = "La observacion no debe superar 500 caracteres")
	private String observacionResolucion;

	// getters/setters
	public EnumEstadoReclamacion getEstado() { return estado; }
	public void setEstado(EnumEstadoReclamacion estado) { this.estado = estado; }
	public String getObservacionResolucion() { return observacionResolucion; }
	public void setObservacionResolucion(String observacionResolucion) { this.observacionResolucion = observacionResolucion; }
}
