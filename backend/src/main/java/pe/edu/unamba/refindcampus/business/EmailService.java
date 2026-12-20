package pe.edu.unamba.refindcampus.business;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import pe.edu.unamba.refindcampus.dto.notification.ObjetoPerdidoNotificacion;

@Service
public class EmailService {

	private static final Logger log = LoggerFactory.getLogger(EmailService.class);
	private static final int TAMANO_LOTE = 50;

	private final JavaMailSender mailSender;
	private final String remitente;
	private final String appBaseUrl;

	public EmailService(java.util.Optional<JavaMailSender> mailSender,
			@Value("${mail.from:}") String remitente,
			@Value("${app.base-url:http://localhost:4200}") String appBaseUrl) {
		this.mailSender = mailSender.orElse(null);
		this.remitente = remitente;
		this.appBaseUrl = appBaseUrl;
	}

	public void enviarNotificacionObjetoPerdido(ObjetoPerdidoNotificacion objeto, List<String> destinatarios) {
		if (destinatarios == null || destinatarios.isEmpty()) {
			log.info("No hay destinatarios para la notificacion del objeto {}", objeto.id());
			return;
		}
		if (mailSender == null) {
			log.warn("JavaMailSender no esta configurado. No se enviara la notificacion del objeto {}.", objeto.id());
			return;
		}
		if (remitente == null || remitente.isBlank()) {
			log.warn("MAIL_FROM_ADDRESS no esta configurada. No se enviara la notificacion del objeto {}.", objeto.id());
			return;
		}

		String asunto = "Nuevo objeto perdido en ReFind Campus";
		String contenido = construirContenido(objeto);

		for (int i = 0; i < destinatarios.size(); i += TAMANO_LOTE) {
			List<String> lote = destinatarios.subList(i, Math.min(i + TAMANO_LOTE, destinatarios.size()));
			try {
				SimpleMailMessage mensaje = new SimpleMailMessage();
				mensaje.setFrom(remitente);
				mensaje.setBcc(lote.toArray(new String[0]));
				mensaje.setSubject(asunto);
				mensaje.setText(contenido);
				mailSender.send(mensaje);
			} catch (Exception e) {
				log.error("Error al enviar notificacion del objeto {} a {} destinatarios", objeto.id(), lote.size(), e);
			}
		}
	}

	private String construirContenido(ObjetoPerdidoNotificacion objeto) {
		String enlace = appBaseUrl + "/objetos/" + objeto.id();
		return "Se ha registrado un nuevo objeto perdido en ReFind Campus.\n\n"
				+ "Titulo: " + objeto.titulo() + "\n"
				+ "Descripcion: " + objeto.descripcion() + "\n"
				+ "Categoria ID: " + objeto.categoriaId() + "\n"
				+ "Lugar: " + objeto.lugar() + "\n"
				+ "Fecha del evento: " + objeto.fechaEvento() + "\n\n"
				+ "Puedes consultar mas detalles en: " + enlace;
	}
}
