package pe.edu.unamba.refindcampus.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;

@Getter
@Setter
public class ResponseCoincidencia {

	private Long id;
	private Long objetoPerdidoId;
	private Long objetoEncontradoId;
	private BigDecimal puntaje;
	private EnumEstadoCoincidencia estado;
	private LocalDateTime fechaDeteccion;
	private LocalDateTime fechaResolucion;
}
