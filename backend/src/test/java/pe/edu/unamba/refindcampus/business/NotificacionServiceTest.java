package pe.edu.unamba.refindcampus.business;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.edu.unamba.refindcampus.dto.notification.ObjetoPerdidoNotificacion;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@ExtendWith(MockitoExtension.class)
class NotificacionServiceTest {

	@Mock
	private RepositoryUsuario repositoryUsuario;

	@Mock
	private EmailService emailService;

	@InjectMocks
	private NotificacionService notificacionService;

	@Test
	void notificaAEstudiantesActivosExcluyendoPublicador() {
		EntityUsuario estudiante1 = new EntityUsuario();
		estudiante1.setId(1L);
		estudiante1.setEmail("estudiante1@test.com");

		EntityUsuario estudiante2 = new EntityUsuario();
		estudiante2.setId(2L);
		estudiante2.setEmail("estudiante2@test.com");

		EntityUsuario publicador = new EntityUsuario();
		publicador.setId(3L);
		publicador.setEmail("publicador@test.com");

		when(repositoryUsuario.findAllByFilters(EnumRolUsuario.ESTUDIANTE, EnumEstadoUsuario.ACTIVO))
				.thenReturn(List.of(estudiante1, estudiante2, publicador));

		ObjetoPerdidoNotificacion objeto = new ObjetoPerdidoNotificacion(10L, 3L, "Titulo", "Descripcion", 1L, "Lugar",
				LocalDateTime.now());

		notificacionService.notificarObjetoPerdido(objeto);

		verify(emailService).enviarNotificacionObjetoPerdido(eq(objeto),
				org.mockito.ArgumentMatchers.argThat(lista -> lista.size() == 2
						&& lista.contains("estudiante1@test.com")
						&& lista.contains("estudiante2@test.com")
						&& !lista.contains("publicador@test.com")));
	}

	@Test
	void filtraCorreosNulosOVacios() {
		EntityUsuario conCorreo = new EntityUsuario();
		conCorreo.setId(1L);
		conCorreo.setEmail("valido@test.com");

		EntityUsuario correoNulo = new EntityUsuario();
		correoNulo.setId(2L);
		correoNulo.setEmail(null);

		EntityUsuario correoVacio = new EntityUsuario();
		correoVacio.setId(3L);
		correoVacio.setEmail("   ");

		when(repositoryUsuario.findAllByFilters(EnumRolUsuario.ESTUDIANTE, EnumEstadoUsuario.ACTIVO))
				.thenReturn(List.of(conCorreo, correoNulo, correoVacio));

		ObjetoPerdidoNotificacion objeto = new ObjetoPerdidoNotificacion(10L, 3L, "Titulo", "Descripcion", 1L, "Lugar",
				LocalDateTime.now());

		notificacionService.notificarObjetoPerdido(objeto);

		verify(emailService).enviarNotificacionObjetoPerdido(eq(objeto),
				org.mockito.ArgumentMatchers.argThat(lista -> lista.size() == 1
						&& lista.contains("valido@test.com")));
	}

	@Test
	void noEnviaCorreoSiNoHayDestinatarios() {
		EntityUsuario publicador = new EntityUsuario();
		publicador.setId(3L);
		publicador.setEmail("publicador@test.com");

		when(repositoryUsuario.findAllByFilters(EnumRolUsuario.ESTUDIANTE, EnumEstadoUsuario.ACTIVO))
				.thenReturn(List.of(publicador));

		ObjetoPerdidoNotificacion objeto = new ObjetoPerdidoNotificacion(10L, 3L, "Titulo", "Descripcion", 1L, "Lugar",
				LocalDateTime.now());

		notificacionService.notificarObjetoPerdido(objeto);

		verify(emailService, never()).enviarNotificacionObjetoPerdido(any(), any());
	}

	@Test
	void noPropagaErrorSiFallaElEnvio() {
		EntityUsuario estudiante = new EntityUsuario();
		estudiante.setId(1L);
		estudiante.setEmail("estudiante@test.com");

		when(repositoryUsuario.findAllByFilters(EnumRolUsuario.ESTUDIANTE, EnumEstadoUsuario.ACTIVO))
				.thenReturn(List.of(estudiante));

		ObjetoPerdidoNotificacion objeto = new ObjetoPerdidoNotificacion(10L, 3L, "Titulo", "Descripcion", 1L, "Lugar",
				LocalDateTime.now());

		org.mockito.Mockito.doThrow(new RuntimeException("SMTP error"))
				.when(emailService).enviarNotificacionObjetoPerdido(any(), any());

		notificacionService.notificarObjetoPerdido(objeto);
	}
}
