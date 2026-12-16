package pe.edu.unamba.refindcampus.dto.request;

import com.fasterxml.jackson.annotation.JsonAnySetter;

public abstract class RequestObjetoEscritura {

	@JsonAnySetter
	public void validarCampoAdicional(String campo, Object valor) {
		if ("usuarioId".equalsIgnoreCase(campo)) {
			throw new IllegalArgumentException("El propietario se obtiene de la identidad autenticada");
		}
	}
}
