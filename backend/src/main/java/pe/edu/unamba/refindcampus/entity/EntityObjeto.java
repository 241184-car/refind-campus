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
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@Entity
@Table(name = "objetos")
@Getter
@Setter
public class EntityObjeto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "titulo", nullable = false, length = 150)
	private String titulo;

	@Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
	private String descripcion;

	@Enumerated(EnumType.STRING)
	@Column(name = "tipo", nullable = false)
	private EnumTipoObjeto tipo;

	@Column(name = "categoria_id", nullable = false)
	private Long categoriaId;

	@Column(name = "usuario_id", nullable = false)
	private Long usuarioId;

	@Column(name = "fecha_evento", nullable = false)
	private LocalDateTime fechaEvento;

	@Column(name = "lugar", nullable = false, length = 200)
	private String lugar;

	@Enumerated(EnumType.STRING)
	@Column(name = "estado", nullable = false)
	private EnumEstadoObjeto estado;

	@Column(name = "imagen_url", length = 500)
	private String imagenUrl;

	@Column(name = "fecha_registro", nullable = false)
	private LocalDateTime fechaRegistro;

	@Column(name = "fecha_actualizacion", nullable = false)
	private LocalDateTime fechaActualizacion;
}
