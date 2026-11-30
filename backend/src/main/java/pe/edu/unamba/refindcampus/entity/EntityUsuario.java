package pe.edu.unamba.refindcampus.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
public class EntityUsuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "keycloak_id", nullable = false, unique = true, length = 64)
	private String keycloakId;

	@Column(name = "nombre", nullable = false, length = 120)
	private String nombre;

	@Column(name = "apellido", nullable = false, length = 120)
	private String apellido;

	@Column(name = "email", nullable = false, unique = true, length = 150)
	private String email;

	@Column(name = "telefono", length = 20)
	private String telefono;

	@Enumerated(EnumType.STRING)
	@Column(name = "rol", nullable = false)
	private EnumRolUsuario rol;

	@Enumerated(EnumType.STRING)
	@Column(name = "estado", nullable = false)
	private EnumEstadoUsuario estado;

	@Column(name = "fecha_registro", nullable = false)
	private LocalDateTime fechaRegistro;

	@Column(name = "fecha_actualizacion", nullable = false)
	private LocalDateTime fechaActualizacion;
}
