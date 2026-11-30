package pe.edu.unamba.refindcampus.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseObjeto {

	private Long id;
	private String titulo;
	private String descripcion;
	private String tipo;
	private Long categoriaId;
	private Long usuarioId;
	private LocalDateTime fechaEvento;
	private String lugar;
	private String estado;
	private String imagenUrl;
	private LocalDateTime fechaRegistro;
	private LocalDateTime fechaActualizacion;
}
