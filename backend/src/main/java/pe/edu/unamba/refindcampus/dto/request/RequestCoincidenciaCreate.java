package pe.edu.unamba.refindcampus.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class RequestCoincidenciaCreate {

	@NotNull(message = "El objeto perdido es obligatorio")
	private Long objetoPerdidoId;

	@NotNull(message = "El objeto encontrado es obligatorio")
	private Long objetoEncontradoId;

	@DecimalMin(value = "0.00", message = "El puntaje no puede ser negativo")
	@DecimalMax(value = "100.00", message = "El puntaje no puede superar 100")
	private BigDecimal puntaje;

	// getters/setters
	public Long getObjetoPerdidoId() { return objetoPerdidoId; }
	public void setObjetoPerdidoId(Long objetoPerdidoId) { this.objetoPerdidoId = objetoPerdidoId; }
	public Long getObjetoEncontradoId() { return objetoEncontradoId; }
	public void setObjetoEncontradoId(Long objetoEncontradoId) { this.objetoEncontradoId = objetoEncontradoId; }
	public BigDecimal getPuntaje() { return puntaje; }
	public void setPuntaje(BigDecimal puntaje) { this.puntaje = puntaje; }
}
