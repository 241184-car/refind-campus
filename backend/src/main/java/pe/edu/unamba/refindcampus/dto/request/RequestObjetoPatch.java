package pe.edu.unamba.refindcampus.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@Getter
@Setter
public class RequestObjetoPatch extends RequestObjetoEscritura {

	@Size(min = 1, max = 150, message = "El titulo debe tener entre 1 y 150 caracteres")
	private String titulo;

	private String descripcion;

	private EnumTipoObjeto tipo;

	private Long categoriaId;

	private LocalDateTime fechaEvento;

	@Size(min = 1, max = 200, message = "El lugar debe tener entre 1 y 200 caracteres")
	private String lugar;

	private EnumEstadoObjeto estado;

	@Size(max = 500, message = "La URL de imagen no debe superar 500 caracteres")
	private String imagenUrl;
}
