package pe.edu.unamba.refindcampus.entity;

import java.math.BigDecimal;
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
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;

@Entity
@Table(name = "coincidencias")
@Getter
@Setter
public class EntityCoincidencia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "objeto_perdido_id", nullable = false)
	private Long objetoPerdidoId;

	@Column(name = "objeto_encontrado_id", nullable = false)
	private Long objetoEncontradoId;

	@Column(name = "puntaje", nullable = false, precision = 5, scale = 2)
	private BigDecimal puntaje;

	@Enumerated(EnumType.STRING)
	@Column(name = "estado", nullable = false)
	private EnumEstadoCoincidencia estado;

	@Column(name = "fecha_deteccion", nullable = false)
	private LocalDateTime fechaDeteccion;

	@Column(name = "fecha_resolucion")
	private LocalDateTime fechaResolucion;
}
