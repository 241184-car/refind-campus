package pe.edu.unamba.refindcampus.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;

public class RequestCoincidenciaUpdate {

	@DecimalMin(value = "0.00", message = "El puntaje no puede ser negativo")
	@DecimalMax(value = "100.00", message = "El puntaje no puede superar 100")
	private BigDecimal puntaje;

	@NotNull(message = "El estado es obligatorio")
	private EnumEstadoCoincidencia estado;

	// getters/setters
	public BigDecimal getPuntaje() { return puntaje; }
	public void setPuntaje(BigDecimal puntaje) { this.puntaje = puntaje; }
	public EnumEstadoCoincidencia getEstado() { return estado; }
	public void setEstado(EnumEstadoCoincidencia estado) { this.estado = estado; }
}
