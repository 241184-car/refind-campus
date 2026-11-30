package pe.edu.unamba.refindcampus.dto.notification;

import java.time.LocalDateTime;

import pe.edu.unamba.refindcampus.entity.EntityObjeto;

public record ObjetoPerdidoNotificacion(
		Long id,
		Long usuarioId,
		String titulo,
		String descripcion,
		Long categoriaId,
		String lugar,
		LocalDateTime fechaEvento) {

	public static ObjetoPerdidoNotificacion from(EntityObjeto objeto) {
		return new ObjetoPerdidoNotificacion(
				objeto.getId(),
				objeto.getUsuarioId(),
				objeto.getTitulo(),
				objeto.getDescripcion(),
				objeto.getCategoriaId(),
				objeto.getLugar(),
				objeto.getFechaEvento());
	}
}
