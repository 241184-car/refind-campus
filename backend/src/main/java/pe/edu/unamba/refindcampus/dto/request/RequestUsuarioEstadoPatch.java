package pe.edu.unamba.refindcampus.dto.request;

import jakarta.validation.constraints.NotNull;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;

public class RequestUsuarioEstadoPatch {

	@NotNull(message = "El estado es obligatorio")
	private EnumEstadoUsuario estado;

	public EnumEstadoUsuario getEstado() { return estado; }
	public void setEstado(EnumEstadoUsuario estado) { this.estado = estado; }
}
