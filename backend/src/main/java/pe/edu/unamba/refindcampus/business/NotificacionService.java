package pe.edu.unamba.refindcampus.business;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import pe.edu.unamba.refindcampus.dto.notification.ObjetoPerdidoNotificacion;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@Service
public class NotificacionService {

	private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

	private final RepositoryUsuario repositoryUsuario;
	private final EmailService emailService;

	public NotificacionService(RepositoryUsuario repositoryUsuario, EmailService emailService) {
		this.repositoryUsuario = repositoryUsuario;
		this.emailService = emailService;
	}

	public void notificarObjetoPerdido(ObjetoPerdidoNotificacion objeto) {
		try {
			List<EntityUsuario> estudiantes = repositoryUsuario.findAllByFilters(EnumRolUsuario.ESTUDIANTE,
					EnumEstadoUsuario.ACTIVO);

			List<String> destinatarios = estudiantes.stream()
					.filter(usuario -> usuario.getEmail() != null && !usuario.getEmail().isBlank())
					.filter(usuario -> !usuario.getId().equals(objeto.usuarioId()))
					.map(EntityUsuario::getEmail)
					.distinct()
					.toList();

			if (destinatarios.isEmpty()) {
				log.info("No hay estudiantes activos con correo para notificar el objeto {}", objeto.id());
				return;
			}

			emailService.enviarNotificacionObjetoPerdido(objeto, destinatarios);
		} catch (Exception e) {
			log.error("Error al notificar el objeto perdido {}", objeto.id(), e);
		}
	}
}
