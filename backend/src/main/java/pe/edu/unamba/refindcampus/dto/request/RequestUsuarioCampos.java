package pe.edu.unamba.refindcampus.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class RequestUsuarioCampos {

	@NotBlank(message = "El nombre es obligatorio")
	@Size(max = 120, message = "El nombre no debe superar 120 caracteres")
	private String nombre;

	@NotBlank(message = "El apellido es obligatorio")
	@Size(max = 120, message = "El apellido no debe superar 120 caracteres")
	private String apellido;

	@NotBlank(message = "El email es obligatorio")
	@Email(message = "El email no es valido")
	@Size(max = 150, message = "El email no debe superar 150 caracteres")
	private String email;

	@Size(max = 20, message = "El telefono no debe superar 20 caracteres")
	private String telefono;
}
