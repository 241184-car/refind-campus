package pe.edu.unamba.refindcampus.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestUsuarioCreate extends RequestUsuarioCampos {

	@NotBlank(message = "El keycloakId es obligatorio")
	@Size(max = 64, message = "El keycloakId no debe superar 64 caracteres")
	private String keycloakId;
}
