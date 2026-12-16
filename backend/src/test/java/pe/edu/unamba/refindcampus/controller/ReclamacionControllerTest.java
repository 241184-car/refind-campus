package pe.edu.unamba.refindcampus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

import pe.edu.unamba.refindcampus.business.BusinessReclamacion;
import pe.edu.unamba.refindcampus.entity.EntityReclamacion;

@ExtendWith(MockitoExtension.class)
class ReclamacionControllerTest {

	@Mock
	private BusinessReclamacion businessReclamacion;

	@InjectMocks
	private ReclamacionController reclamacionController;

	@Test
	void getAllReturnsOk() {
		Jwt jwt = adminJwt();
		when(businessReclamacion.getAll(null, null, null, jwt)).thenReturn(List.of());
		assertEquals(HttpStatus.OK, reclamacionController.getAll(null, null, null, jwt).getStatusCode());
	}

	@Test
	void getByIdReturnsOk() {
		EntityReclamacion entity = new EntityReclamacion();
		entity.setId(1L);
		entity.setObjetoId(1L);
		entity.setUsuarioId(1L);
		entity.setMensaje("Mensaje");
		Jwt jwt = adminJwt();
		when(businessReclamacion.getById(1L, jwt)).thenReturn(entity);
		assertEquals(HttpStatus.OK, reclamacionController.getById(1L, jwt).getStatusCode());
	}

	private Jwt adminJwt() {
		return Jwt.withTokenValue("token")
				.header("alg", "none")
				.claim("sub", "admin")
				.claim("realm_access", Map.of("roles", List.of("ADMIN")))
				.build();
	}
}
