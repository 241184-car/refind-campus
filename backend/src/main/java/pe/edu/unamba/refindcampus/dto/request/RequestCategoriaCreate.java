package pe.edu.unamba.refindcampus.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestCategoriaCreate {

	@NotBlank(message = "El nombre es obligatorio")
	@Size(max = 80, message = "El nombre no debe superar 80 caracteres")
	private String nombre;

	@Size(max = 255, message = "La descripcion no debe superar 255 caracteres")
	private String descripcion;

	private Boolean activo;
}
