package pe.edu.unamba.refindcampus.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import pe.edu.unamba.refindcampus.business.BusinessCategoria;
import pe.edu.unamba.refindcampus.entity.EntityCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.security.KeycloakJwtAuthenticationConverter;
import pe.edu.unamba.refindcampus.security.SecurityConfig;

@SpringJUnitWebConfig(CategoriaControllerSecurityTest.Config.class)
class CategoriaControllerSecurityTest {
	private static final String API = "/api/categorias";

	@Configuration
	@EnableWebMvc
	@EnableWebSecurity
	@Import({SecurityConfig.class, KeycloakJwtAuthenticationConverter.class, CategoriaController.class})
	static class Config {
		@Bean
		BusinessCategoria businessCategoria() {
			return mock(BusinessCategoria.class);
		}

		@Bean
		RepositoryUsuario repositoryUsuario() {
			return mock(RepositoryUsuario.class);
		}

		@Bean
		JwtDecoder jwtDecoder() {
			return token -> Jwt.withTokenValue(token).header("alg", "RS256").subject("usuario-sintetico")
					.claim("realm_access", Map.of("roles", List.of(token))).build();
		}
	}

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private FilterChainProxy filters;

	@Autowired
	private BusinessCategoria business;

	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		reset(business);
		mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(filters).build();
	}

	@Test
	void openApiRoutesRequireAuthenticationByDefault() throws Exception {
		for (String ruta : List.of("/docs", "/api-docs", "/api-docs.yaml",
				"/api-docs/swagger-config", "/swagger-ui/index.html")) {
			mvc.perform(get(ruta)).andExpect(status().isUnauthorized());
		}
	}

	@Test
	void studentAndAdministratorCanReadWithoutBreakingThePublicCatalog() throws Exception {
		when(business.getAll()).thenReturn(List.of(new EntityCategoria()));
		when(business.getById(1L)).thenReturn(new EntityCategoria());
		for (String role : List.of("ADMIN", "ESTUDIANTE")) {
			mvc.perform(get(API).header("Authorization", "Bearer " + role)).andExpect(status().isOk());
			mvc.perform(get(API + "/1").header("Authorization", "Bearer " + role)).andExpect(status().isOk());
		}
		mvc.perform(get(API)).andExpect(status().isOk());
		mvc.perform(get(API + "/1")).andExpect(status().isOk());
	}

	@Test
	void studentCannotWriteCategories() throws Exception {
		for (Operacion operacion : escrituras()) {
			mvc.perform(operacion.request().header("Authorization", "Bearer ESTUDIANTE"))
					.andExpect(status().isForbidden());
		}
		verifyNoInteractions(business);
	}

	@Test
	void unauthenticatedWritesRequireAuthentication() throws Exception {
		for (Operacion operacion : escrituras()) {
			mvc.perform(operacion.request()).andExpect(status().isUnauthorized());
		}
		verifyNoInteractions(business);
	}

	@Test
	void administratorCanCreateEditToggleAndDelete() throws Exception {
		var categoria = new EntityCategoria();
		when(business.create(any())).thenReturn(categoria);
		when(business.update(eq(1L), any())).thenReturn(categoria);
		when(business.patch(eq(1L), any())).thenReturn(categoria);
		for (Operacion operacion : escrituras()) {
			mvc.perform(operacion.request().header("Authorization", "Bearer ADMIN"))
					.andExpect(status().is(operacion.status().value()));
		}
		verify(business).patch(eq(1L), argThat(request -> Boolean.TRUE.equals(request.getActivo())));
		verify(business).patch(eq(1L), argThat(request -> Boolean.FALSE.equals(request.getActivo())));
		verify(business).delete(1L);
	}

	private List<Operacion> escrituras() {
		return List.of(
				new Operacion(post(API).contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"Prueba\"}"), HttpStatus.CREATED),
				new Operacion(put(API + "/1").contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"Actualizada\",\"activo\":true}"), HttpStatus.OK),
				new Operacion(patch(API + "/1").contentType(MediaType.APPLICATION_JSON)
						.content("{\"activo\":true}"), HttpStatus.OK),
				new Operacion(patch(API + "/1").contentType(MediaType.APPLICATION_JSON)
						.content("{\"activo\":false}"), HttpStatus.OK),
				new Operacion(delete(API + "/1"), HttpStatus.NO_CONTENT));
	}

	private record Operacion(MockHttpServletRequestBuilder request, HttpStatus status) {}
}
