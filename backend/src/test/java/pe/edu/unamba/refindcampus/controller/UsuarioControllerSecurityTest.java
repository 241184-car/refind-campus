package pe.edu.unamba.refindcampus.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import pe.edu.unamba.refindcampus.business.BusinessUsuario;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.security.KeycloakJwtAuthenticationConverter;
import pe.edu.unamba.refindcampus.security.SecurityConfig;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;

@SpringJUnitWebConfig(UsuarioControllerSecurityTest.Config.class)
class UsuarioControllerSecurityTest {

	private static final String API = "/api/usuarios";
	private static final String PERFIL = """
			{"nombre":"Usuario","apellido":"Prueba","email":"usuario@example.com"}
			""";

	@Configuration
	@EnableWebMvc
	@EnableWebSecurity
	@Import({SecurityConfig.class, KeycloakJwtAuthenticationConverter.class, UsuarioController.class})
	static class Config {
		@Bean
		BusinessUsuario businessUsuario() {
			return mock(BusinessUsuario.class);
		}

		@Bean
		RepositoryUsuario repositoryUsuario() {
			return mock(RepositoryUsuario.class);
		}

		@Bean
		JwtDecoder jwtDecoder() {
			return token -> {
				if (!List.of("ESTUDIANTE", "ADMIN").contains(token)) {
					throw new BadJwtException("Credencial de prueba no válida");
				}
				return Jwt.withTokenValue(token).header("alg", "RS256").subject(subject(token))
						.claim("realm_access", Map.of("roles", List.of(token))).build();
			};
		}
	}

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private FilterChainProxy filters;

	@Autowired
	private BusinessUsuario business;

	@Autowired
	private RepositoryUsuario repositoryUsuario;

	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		reset(business);
		reset(repositoryUsuario);
		mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(filters).build();
	}

	@Test
	void studentCannotReadOrModifyAdministrativeResources() throws Exception {
		for (Operacion operacion : operacionesAdministrativas()) {
			mvc.perform(operacion.request().header("Authorization", "Bearer ESTUDIANTE"))
					.andExpect(status().isForbidden());
		}
		verifyNoInteractions(business);
	}

	@Test
	void administratorCanUseAdministrativeOperations() throws Exception {
		EntityUsuario usuario = perfil("kc-perfil");
		when(business.getAll(null, null)).thenReturn(List.of(usuario));
		when(business.getById(1L)).thenReturn(usuario);
		when(business.getByKeycloakId("kc-perfil")).thenReturn(usuario);
		when(business.create(any())).thenReturn(usuario);
		when(business.updateEstado(eq(1L), any())).thenReturn(usuario);

		for (Operacion operacion : operacionesAdministrativas()) {
			mvc.perform(operacion.request().header("Authorization", "Bearer ADMIN"))
					.andExpect(status().is(operacion.status().value()));
		}
	}

	@Test
	void studentCanUpdateOwnProfile() throws Exception {
		when(business.updateProfile(eq(1L), any(), any())).thenReturn(perfil("estudiante-sintetico"));

		mvc.perform(put(API + "/1/perfil").contentType(MediaType.APPLICATION_JSON).content(PERFIL)
				.header("Authorization", "Bearer ESTUDIANTE"))
				.andExpect(status().isOk());
	}

	@Test
	void meReturnsTheProfileOfTheAuthenticatedSubjectForBothRoles() throws Exception {
		for (String role : List.of("ESTUDIANTE", "ADMIN")) {
			String sub = subject(role);
			when(business.getOrCreateFromJwt(argThat(jwt -> jwt != null && sub.equals(jwt.getSubject()))))
					.thenReturn(perfil(sub));
			mvc.perform(get(API + "/me").header("Authorization", "Bearer " + role))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.keycloakId").value(sub));
		}
	}

	@Test
	void inactiveOrBlockedLocalAccountIsRejectedWithAValidToken() throws Exception {
		for (EnumEstadoUsuario estado : List.of(EnumEstadoUsuario.INACTIVO, EnumEstadoUsuario.BLOQUEADO)) {
			EntityUsuario cuenta = perfil("estudiante-sintetico");
			cuenta.setEstado(estado);
			when(repositoryUsuario.findByKeycloakId("estudiante-sintetico")).thenReturn(Optional.of(cuenta));

			mvc.perform(get(API + "/me").header("Authorization", "Bearer ESTUDIANTE"))
					.andExpect(status().isUnauthorized());
		}
		verifyNoInteractions(business);
	}

	@Test
	void authenticationIsRequiredForMeAndAdministrativeRoutes() throws Exception {
		mvc.perform(get(API + "/me")).andExpect(status().isUnauthorized());
		mvc.perform(get(API + "/me").header("Authorization", "Bearer invalido")).andExpect(status().isUnauthorized());
		for (Operacion operacion : operacionesAdministrativas()) {
			mvc.perform(operacion.request()).andExpect(status().isUnauthorized());
		}
		for (Operacion operacion : operacionesAutenticadas()) {
			mvc.perform(operacion.request()).andExpect(status().isUnauthorized());
		}
		verifyNoInteractions(business);
	}

	private static String subject(String role) {
		return role.equals("ADMIN") ? "admin-sintetico" : "estudiante-sintetico";
	}

	private EntityUsuario perfil(String sub) {
		var usuario = new EntityUsuario();
		usuario.setId(1L);
		usuario.setKeycloakId(sub);
		return usuario;
	}

	private List<Operacion> operacionesAdministrativas() {
		return List.of(
				new Operacion(get(API), HttpStatus.OK),
				new Operacion(get(API + "/1"), HttpStatus.OK),
				new Operacion(get(API + "/keycloak/kc-perfil"), HttpStatus.OK),
				new Operacion(post(API).contentType(MediaType.APPLICATION_JSON)
						.content(PERFIL.replace("{", "{\"keycloakId\":\"kc-perfil\",")), HttpStatus.CREATED),
				new Operacion(patch(API + "/1/estado").contentType(MediaType.APPLICATION_JSON)
						.content("{\"estado\":\"ACTIVO\"}"), HttpStatus.OK),
				new Operacion(delete(API + "/1"), HttpStatus.NO_CONTENT));
	}

	private List<Operacion> operacionesAutenticadas() {
		return List.of(
				new Operacion(put(API + "/1/perfil").contentType(MediaType.APPLICATION_JSON).content(PERFIL),
						HttpStatus.OK));
	}

	private record Operacion(MockHttpServletRequestBuilder request, HttpStatus status) {}
}
