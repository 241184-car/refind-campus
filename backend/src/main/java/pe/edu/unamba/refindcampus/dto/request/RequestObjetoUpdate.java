package pe.edu.unamba.refindcampus.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@Getter
@Setter
public class RequestObjetoUpdate {

	@NotBlank(message = "El titulo es obligatorio")
	@Size(max = 150, message = "El titulo no debe superar 150 caracteres")
	private String titulo;

	@NotBlank(message = "La descripcion es obligatoria")
	private String descripcion;

	@NotNull(message = "El tipo es obligatorio")
	private EnumTipoObjeto tipo;

	@NotNull(message = "La categoria es obligatoria")
	private Long categoriaId;

	@NotNull(message = "El usuario es obligatorio")
	private Long usuarioId;

	@NotNull(message = "La fecha del evento es obligatoria")
	private LocalDateTime fechaEvento;

	@NotBlank(message = "El lugar es obligatorio")
	@Size(max = 200, message = "El lugar no debe superar 200 caracteres")
	private String lugar;

	@NotNull(message = "El estado es obligatorio")
	private EnumEstadoObjeto estado;

	@Size(max = 500, message = "La URL de imagen no debe superar 500 caracteres")
	private String imagenUrl;
}
