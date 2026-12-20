package pe.edu.unamba.refindcampus.controller;

import static org.mockito.ArgumentMatchers.any;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import pe.edu.unamba.refindcampus.business.BusinessCoincidencia;
import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.security.KeycloakJwtAuthenticationConverter;
import pe.edu.unamba.refindcampus.security.SecurityConfig;

@SpringJUnitWebConfig(CoincidenciaControllerSecurityTest.Config.class)
@TestPropertySource(properties = "refind.openapi.anonymous-access=true")
class CoincidenciaControllerSecurityTest {

	private static final String API = "/api/coincidencias";

	@Configuration
	@EnableWebMvc
	@EnableWebSecurity
	@Import({SecurityConfig.class, KeycloakJwtAuthenticationConverter.class, CoincidenciaController.class})
	static class Config {
		@Bean
		BusinessCoincidencia businessCoincidencia() {
			return mock(BusinessCoincidencia.class);
		}

		@Bean
		RepositoryUsuario repositoryUsuario() {
			return mock(RepositoryUsuario.class);
		}

		@Bean
		JwtDecoder jwtDecoder() {
			return token -> Jwt.withTokenValue(token).header("alg", "RS256").subject("usuario-prueba")
					.claim("realm_access", Map.of("roles", List.of(token))).build();
		}
	}

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private FilterChainProxy filters;

	@Autowired
	private BusinessCoincidencia business;

	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		reset(business);
		mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(filters).build();
	}

	@Test
	void openApiOptInAllowsOnlyDocumentationReadsToReachMvc() throws Exception {
		// MVC de prueba no carga Springdoc. Un 404 demuestra que la petición pasó el filtro de seguridad.
		for (String ruta : List.of("/docs", "/api-docs", "/api-docs.yaml",
				"/api-docs/swagger-config", "/swagger-ui/index.html")) {
			mvc.perform(get(ruta)).andExpect(status().isNotFound());
		}
		mvc.perform(post("/api-docs")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api-docs/cualquier-cosa")).andExpect(status().isUnauthorized());
	}

	@Test
	void studentCannotConfirmRejectReplaceOrDelete() throws Exception {
		for (MockHttpServletRequestBuilder request : administrativeRequests()) {
			mvc.perform(request.header("Authorization", "Bearer ESTUDIANTE")).andExpect(status().isForbidden());
		}
		verifyNoInteractions(business);
	}

	@Test
	void administratorCanUseAllAdministrativeEndpoints() throws Exception {
		var coincidencia = new EntityCoincidencia();
		when(business.update(eq(1L), any())).thenReturn(coincidencia);
		when(business.updateEstado(eq(1L), any())).thenReturn(coincidencia);
		for (MockHttpServletRequestBuilder request : administrativeRequests()) {
			mvc.perform(request.header("Authorization", "Bearer ADMIN")).andExpect(status().is2xxSuccessful());
		}
	}

	@Test
	void authenticatedStudentCanReadAndCreate() throws Exception {
		when(business.getAll(null, null, null)).thenReturn(List.of());
		when(business.getById(1L)).thenReturn(new EntityCoincidencia());
		when(business.create(any())).thenReturn(new EntityCoincidencia());
		mvc.perform(get(API).header("Authorization", "Bearer ESTUDIANTE")).andExpect(status().isOk());
		mvc.perform(get(API + "/1").header("Authorization", "Bearer ESTUDIANTE")).andExpect(status().isOk());
		mvc.perform(post(API).header("Authorization", "Bearer ESTUDIANTE").contentType(MediaType.APPLICATION_JSON)
				.content("{\"objetoPerdidoId\":1,\"objetoEncontradoId\":2}")).andExpect(status().isCreated());
	}

	@Test
	void unauthenticatedRequestsAreRejected() throws Exception {
		mvc.perform(get(API)).andExpect(status().isUnauthorized());
		for (MockHttpServletRequestBuilder request : administrativeRequests()) {
			mvc.perform(request).andExpect(status().isUnauthorized());
		}
		verifyNoInteractions(business);
	}

	private List<MockHttpServletRequestBuilder> administrativeRequests() {
		return List.of(
				put(API + "/1").contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"CONFIRMADA\"}"),
				patch(API + "/1/estado").contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"CONFIRMADA\"}"),
				patch(API + "/1/estado").contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"RECHAZADA\"}"),
				delete(API + "/1"));
	}
}
