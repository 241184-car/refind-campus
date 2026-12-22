package pe.edu.unamba.refindcampus.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestCategoriaUpdate extends RequestCategoriaCampos {
	@NotNull(message = "El estado activo es obligatorio")
	private Boolean activo;
}
