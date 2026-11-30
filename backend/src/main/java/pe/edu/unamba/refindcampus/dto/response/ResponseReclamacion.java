package pe.edu.unamba.refindcampus.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@Getter
@Setter
public class ResponseReclamacion {

	private Long id;
	private Long objetoId;
	private Long usuarioId;
	private String mensaje;
	private EnumEstadoReclamacion estado;
	private LocalDateTime fechaReclamacion;
	private LocalDateTime fechaResolucion;
	private String observacionResolucion;
}
