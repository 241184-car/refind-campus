package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioCreate;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@ExtendWith(MockitoExtension.class)
class BusinessUsuarioTest {

	@Mock
	private RepositoryUsuario repositoryUsuario;

	@InjectMocks
	private BusinessUsuario businessUsuario;

	@Test
	void createDuplicateKeycloakIdThrowsConflict() {
		when(repositoryUsuario.existsByKeycloakId("kc-1")).thenReturn(true);

		RequestUsuarioCreate request = new RequestUsuarioCreate();
		request.setKeycloakId("kc-1");
		request.setNombre("Ana");
		request.setApellido("Quispe");
		request.setEmail("ana@test.com");

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.create(request));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	@Test
	void getOrCreateFromJwtPreservesExistingProfile() {
		EntityUsuario existing = new EntityUsuario();
		existing.setId(1L);
		existing.setKeycloakId("kc-jon");
		existing.setNombre("Jon");
		existing.setApellido("Doe");
		existing.setEmail("jon@test.com");
		existing.setTelefono(null);
		existing.setRol(EnumRolUsuario.ESTUDIANTE);
		existing.setEstado(EnumEstadoUsuario.INACTIVO);
		existing.setFechaRegistro(LocalDateTime.now());
		existing.setFechaActualizacion(LocalDateTime.now());

		when(repositoryUsuario.findByKeycloakId("kc-jon")).thenReturn(Optional.of(existing));
		when(repositoryUsuario.save(any(EntityUsuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.subject("kc-jon")
				.claim("given_name", "Nombre del token")
				.claim("family_name", "Doe")
				.claim("email", "jon@test.com")
				.claim("telefono", "000000000")
				.claim("realm_access", Map.of("roles", List.of("ADMIN")))
				.build();

		EntityUsuario result = businessUsuario.getOrCreateFromJwt(jwt);

		assertEquals("Jon", result.getNombre());
		assertEquals(null, result.getTelefono());
		assertEquals(EnumEstadoUsuario.INACTIVO, result.getEstado());
		assertEquals(EnumRolUsuario.ADMIN, result.getRol());
		verify(repositoryUsuario, never()).saveAndFlush(any());
	}

	@Test
	void returnsTheProfileInsertedByAConcurrentRequestForTheSameSubject() {
		EntityUsuario existing = new EntityUsuario();
		existing.setId(1L);
		existing.setKeycloakId("kc-concurrente");
		existing.setRol(EnumRolUsuario.ESTUDIANTE);
		when(repositoryUsuario.findByKeycloakId("kc-concurrente"))
				.thenReturn(Optional.empty(), Optional.of(existing));
		when(repositoryUsuario.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicado"));

		Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("kc-concurrente").build();

		assertEquals(existing, businessUsuario.getOrCreateFromJwt(jwt));
	}
}
