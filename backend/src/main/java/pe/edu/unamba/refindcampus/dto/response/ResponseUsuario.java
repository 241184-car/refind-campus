package pe.edu.unamba.refindcampus.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@Getter
@Setter
public class ResponseUsuario {

	private Long id;
	private String keycloakId;
	private String nombre;
	private String apellido;
	private String email;
	private String telefono;
	private EnumRolUsuario rol;
	private EnumEstadoUsuario estado;
	private LocalDateTime fechaRegistro;
	private LocalDateTime fechaActualizacion;
}
