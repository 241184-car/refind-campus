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
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@Entity
@Table(name = "reclamaciones")
@Getter
@Setter
public class EntityReclamacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "objeto_id", nullable = false)
	private Long objetoId;

	@Column(name = "usuario_id", nullable = false)
	private Long usuarioId;

	@Column(name = "mensaje", nullable = false, columnDefinition = "TEXT")
	private String mensaje;

	@Enumerated(EnumType.STRING)
	@Column(name = "estado", nullable = false)
	private EnumEstadoReclamacion estado;

	@Column(name = "fecha_reclamacion", nullable = false)
	private LocalDateTime fechaReclamacion;

	@Column(name = "fecha_resolucion")
	private LocalDateTime fechaResolucion;

	@Column(name = "observacion_resolucion", length = 500)
	private String observacionResolucion;
}
