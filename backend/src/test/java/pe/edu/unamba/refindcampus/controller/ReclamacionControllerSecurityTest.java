package pe.edu.unamba.refindcampus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import pe.edu.unamba.refindcampus.business.BusinessReclamacion;
import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionResolver;
import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@SpringJUnitConfig(ReclamacionControllerSecurityTest.MethodSecurityConfig.class)
class ReclamacionControllerSecurityTest {

	@Configuration
	@EnableMethodSecurity
	static class MethodSecurityConfig {

		@Bean
		BusinessReclamacion businessReclamacion() {
			return mock(BusinessReclamacion.class);
		}

		@Bean
		ReclamacionController reclamacionController(BusinessReclamacion businessReclamacion) {
			return new ReclamacionController(businessReclamacion);
		}
	}

	@Autowired
	private ReclamacionController reclamacionController;

	@Autowired
	private BusinessReclamacion businessReclamacion;

	@BeforeEach
	void setUp() {
		reset(businessReclamacion);
		SecurityContextHolder.clearContext();
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void estudianteNoPuedeResolverUnaReclamacion() {
		autenticar("ESTUDIANTE");

		assertThrows(AccessDeniedException.class,
				() -> reclamacionController.resolver(1L, solicitud(EnumEstadoReclamacion.APROBADA)));
		verifyNoInteractions(businessReclamacion);
	}

	@Test
	void usuarioAnonimoNoPuedeResolverUnaReclamacion() {
		assertThrows(AuthenticationException.class,
				() -> reclamacionController.resolver(1L, solicitud(EnumEstadoReclamacion.RECHAZADA)));
		verifyNoInteractions(businessReclamacion);
	}

	@Test
	void administradorPuedeResolverUnaReclamacion() {
		autenticar("ADMIN");
		EntityReclamacion entity = new EntityReclamacion();
		entity.setId(1L);
		entity.setEstado(EnumEstadoReclamacion.APROBADA);
		when(businessReclamacion.resolver(eq(1L), any(RequestReclamacionResolver.class))).thenReturn(entity);

		RequestReclamacionResolver request = solicitud(EnumEstadoReclamacion.APROBADA);
		var response = reclamacionController.resolver(1L, request);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(businessReclamacion).resolver(1L, request);
	}

	private void autenticar(String... roles) {
		var authorities = Arrays.stream(roles)
				.map(rol -> new SimpleGrantedAuthority("ROLE_" + rol))
				.toList();
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken("usuario-prueba", "no-aplica", authorities));
	}

	private RequestReclamacionResolver solicitud(EnumEstadoReclamacion estado) {
		RequestReclamacionResolver request = new RequestReclamacionResolver();
		request.setEstado(estado);
		return request;
	}
}
