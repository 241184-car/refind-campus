package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import pe.edu.unamba.refindcampus.dto.notification.ObjetoPerdidoNotificacion;

class EmailServiceTest {

	private static ObjetoPerdidoNotificacion objeto() {
		return new ObjetoPerdidoNotificacion(1L, 1L, "Mochila", "Negra", 1L, "Biblioteca",
				LocalDateTime.of(2026, 4, 10, 9, 30));
	}

	@Test
	void noEnviaCuandoNoHayJavaMailSender() {
		EmailService service = new EmailService(java.util.Optional.empty(), "from@test.com", "http://localhost:4200");

		service.enviarNotificacionObjetoPerdido(objeto(), List.of("a@test.com"));

		// No hay mock que verificar; el metodo debe completarse sin excepcion.
		assertTrue(true);
	}

	@Test
	void noEnviaCuandoNoHayDestinatarios() {
		JavaMailSender mailSender = Mockito.mock(JavaMailSender.class);
		EmailService service = new EmailService(java.util.Optional.of(mailSender), "from@test.com", "http://localhost:4200");

		service.enviarNotificacionObjetoPerdido(objeto(), List.of());

		org.mockito.Mockito.verifyNoInteractions(mailSender);
	}

	@Test
	void noEnviaCuandoFaltaElRemitente() {
		JavaMailSender mailSender = Mockito.mock(JavaMailSender.class);
		EmailService service = new EmailService(java.util.Optional.of(mailSender), "", "http://localhost:4200");

		service.enviarNotificacionObjetoPerdido(objeto(), List.of("destinatario@example.com"));

		Mockito.verifyNoInteractions(mailSender);
	}

	@Test
	void enviaCorreoConBccYAsuntoCorrecto() {
		JavaMailSender mailSender = Mockito.mock(JavaMailSender.class);
		EmailService service = new EmailService(java.util.Optional.of(mailSender), "from@test.com", "http://localhost:4200");

		service.enviarNotificacionObjetoPerdido(objeto(), List.of("a@test.com", "b@test.com"));

		ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
		verify(mailSender).send(captor.capture());
		SimpleMailMessage message = captor.getValue();

		assertEquals("Nuevo objeto perdido en ReFind Campus", message.getSubject());
		assertArrayEquals(new String[] { "a@test.com", "b@test.com" }, message.getBcc());
		assertEquals("from@test.com", message.getFrom());
		assertTrue(message.getText().contains("Titulo: Mochila"));
		assertTrue(message.getText().contains("http://localhost:4200/objetos/1"));
	}

	@Test
	void noPropagaErrorSmtp() {
		JavaMailSender mailSender = Mockito.mock(JavaMailSender.class);
		doThrow(new RuntimeException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));
		EmailService service = new EmailService(java.util.Optional.of(mailSender), "from@test.com", "http://localhost:4200");

		service.enviarNotificacionObjetoPerdido(objeto(), List.of("a@test.com"));

		verify(mailSender).send(any(SimpleMailMessage.class));
	}

	@Test
	void enviaPorLotesDe50Destinatarios() {
		JavaMailSender mailSender = Mockito.mock(JavaMailSender.class);
		EmailService service = new EmailService(java.util.Optional.of(mailSender), "from@test.com", "http://localhost:4200");

		List<String> destinatarios = new ArrayList<>();
		for (int i = 0; i < 51; i++) {
			destinatarios.add("user" + i + "@test.com");
		}

		service.enviarNotificacionObjetoPerdido(objeto(), destinatarios);

		org.mockito.Mockito.verify(mailSender, org.mockito.Mockito.times(2)).send(any(SimpleMailMessage.class));
	}
}
