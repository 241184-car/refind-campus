package pe.edu.unamba.refindcampus.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;

@ExtendWith(MockitoExtension.class)
class KeycloakJwtAuthenticationConverterTest {

	@Mock
	private RepositoryUsuario repositoryUsuario;

	@InjectMocks
	private KeycloakJwtAuthenticationConverter converter;

	@Test
	void activeAccountKeepsAuthoritiesFromKeycloakToken() {
		when(repositoryUsuario.findByKeycloakId("kc-1"))
				.thenReturn(Optional.of(cuenta(EnumEstadoUsuario.ACTIVO)));

		JwtAuthenticationToken token = converter.convert(jwt("kc-1", List.of("ADMIN", "ESTUDIANTE")));

		List<String> authorities = token.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.toList();
		assertTrue(authorities.contains("ROLE_ADMIN"));
		assertTrue(authorities.contains("ROLE_ESTUDIANTE"));
	}

	@Test
	void tokenWithoutAdminRoleHasNoAdminAuthorityEvenIfLocalProfileWasAdmin() {
		EntityUsuario local = cuenta(EnumEstadoUsuario.ACTIVO);
		local.setRol(pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario.ADMIN);
		when(repositoryUsuario.findByKeycloakId("kc-1")).thenReturn(Optional.of(local));

		JwtAuthenticationToken token = converter.convert(jwt("kc-1", List.of("ESTUDIANTE")));

		assertFalse(token.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())));
	}

	@Test
	void inactiveAccountIsRejected() {
		when(repositoryUsuario.findByKeycloakId("kc-1"))
				.thenReturn(Optional.of(cuenta(EnumEstadoUsuario.INACTIVO)));

		assertThrows(BadCredentialsException.class,
				() -> converter.convert(jwt("kc-1", List.of("ESTUDIANTE"))));
	}

	@Test
	void blockedAccountIsRejected() {
		when(repositoryUsuario.findByKeycloakId("kc-1"))
				.thenReturn(Optional.of(cuenta(EnumEstadoUsuario.BLOQUEADO)));

		assertThrows(BadCredentialsException.class,
				() -> converter.convert(jwt("kc-1", List.of("ADMIN"))));
	}

	@Test
	void accountWithoutLocalProfileIsAllowed() {
		when(repositoryUsuario.findByKeycloakId("kc-nuevo")).thenReturn(Optional.empty());

		JwtAuthenticationToken token = converter.convert(jwt("kc-nuevo", List.of("ESTUDIANTE")));

		assertEquals(1, token.getAuthorities().size());
	}

	@Test
	void tokenWithoutRealmRolesHasNoAuthorities() {
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "RS256").subject("kc-1").build();
		when(repositoryUsuario.findByKeycloakId("kc-1")).thenReturn(Optional.empty());

		JwtAuthenticationToken token = converter.convert(jwt);

		assertTrue(token.getAuthorities().isEmpty());
	}

	private EntityUsuario cuenta(EnumEstadoUsuario estado) {
		EntityUsuario entity = new EntityUsuario();
		entity.setKeycloakId("kc-1");
		entity.setEstado(estado);
		return entity;
	}

	private Jwt jwt(String subject, List<String> roles) {
		return Jwt.withTokenValue("token").header("alg", "RS256").subject(subject)
				.claim("realm_access", Map.of("roles", roles))
				.build();
	}
}
