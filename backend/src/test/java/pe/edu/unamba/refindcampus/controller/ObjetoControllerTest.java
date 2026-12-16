package pe.edu.unamba.refindcampus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.business.BusinessObjeto;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoCreate;
import pe.edu.unamba.refindcampus.dto.response.ResponseObjeto;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@ExtendWith(MockitoExtension.class)
class ObjetoControllerTest {

	private final JwtAuthenticationToken authentication = new JwtAuthenticationToken(
			Jwt.withTokenValue("fixture").header("alg", "none").subject("estudiante").build(), List.of());

	@Mock
	private BusinessObjeto businessObjeto;

	@InjectMocks
	private ObjetoController objetoController;

	@Test
	void getAllReturnsOk() {
		when(businessObjeto.getAll(null, null, null, null)).thenReturn(List.of());

		var response = objetoController.getAll(null, null, null, null);

		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void getByIdReturnsOk() {
		EntityObjeto entity = new EntityObjeto();
		entity.setId(1L);
		entity.setTitulo("Objeto");
		entity.setTipo(EnumTipoObjeto.PERDIDO);
		entity.setEstado(EnumEstadoObjeto.REGISTRADO);
		entity.setFechaRegistro(LocalDateTime.now());
		entity.setFechaActualizacion(LocalDateTime.now());
		when(businessObjeto.getById(1L)).thenReturn(entity);

		var response = objetoController.getById(1L);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("Objeto", response.getBody().getTitulo());
	}

	@Test
	void getByIdNotFoundThrows() {
		when(businessObjeto.getById(99L))
				.thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

		assertThrows(ResponseStatusException.class, () -> objetoController.getById(99L));
	}

	@Test
	void createReturnsCreated() {
		RequestObjetoCreate request = new RequestObjetoCreate();
		request.setTitulo("Objeto");
		request.setDescripcion("Descripcion");
		request.setTipo(EnumTipoObjeto.PERDIDO);
		request.setCategoriaId(1L);
		request.setFechaEvento(LocalDateTime.now());
		request.setLugar("Lugar");

		EntityObjeto entity = new EntityObjeto();
		entity.setId(1L);
		entity.setTitulo("Objeto");
		entity.setTipo(EnumTipoObjeto.PERDIDO);
		entity.setEstado(EnumEstadoObjeto.REGISTRADO);
		entity.setFechaRegistro(LocalDateTime.now());
		entity.setFechaActualizacion(LocalDateTime.now());
		when(businessObjeto.create(request, authentication)).thenReturn(entity);

		var response = objetoController.create(request, authentication);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
	}

	@Test
	void deleteReturnsNoContent() {
		doNothing().when(businessObjeto).delete(1L, authentication);

		var response = objetoController.delete(1L, authentication);

		assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
	}

	@Test
	void rejectsOwnerPropertyBeforeAnyWrite() throws Exception {
		var mvc = MockMvcBuilders.standaloneSetup(objetoController).build();
		for (HttpMethod method : List.of(HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH)) {
			String path = HttpMethod.POST.equals(method) ? "/api/objetos" : "/api/objetos/1";
			for (String owner : List.of("99", "null")) {
				mvc.perform(request(method, path).principal(authentication).contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"titulo":"Objeto","descripcion":"Descripción","tipo":"PERDIDO","categoriaId":1,
								"fechaEvento":"2026-01-01T12:00:00","lugar":"Campus","usuarioId":%s}
								""".formatted(owner)))
						.andExpect(status().isBadRequest());
			}
		}
		verifyNoInteractions(businessObjeto);
	}
}
