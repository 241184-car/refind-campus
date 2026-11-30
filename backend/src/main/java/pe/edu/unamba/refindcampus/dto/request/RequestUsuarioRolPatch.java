package pe.edu.unamba.refindcampus.dto.request;

import jakarta.validation.constraints.NotNull;

import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

public class RequestUsuarioRolPatch {

	@NotNull(message = "El rol es obligatorio")
	private EnumRolUsuario rol;

	public EnumRolUsuario getRol() { return rol; }
	public void setRol(EnumRolUsuario rol) { this.rol = rol; }
}
