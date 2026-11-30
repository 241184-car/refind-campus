package pe.edu.unamba.refindcampus.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseCategoria {

	private Long id;
	private String nombre;
	private String descripcion;
	private Boolean activo;
	private LocalDateTime fechaCreacion;
}
