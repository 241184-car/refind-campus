package pe.edu.unamba.refindcampus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.business.BusinessObjeto;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoCreate;
import pe.edu.unamba.refindcampus.dto.response.ResponseObjeto;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@ExtendWith(MockitoExtension.class)
class ObjetoControllerTest {

	@Mock
	private BusinessObjeto businessObjeto;

	@InjectMocks
	private ObjetoController objetoController;

	@Test
	void getAllReturnsOk() {
		when(businessObjeto.getAll(null, null, null)).thenReturn(List.of());

		var response = objetoController.getAll(null, null, null);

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
		request.setUsuarioId(1L);
		request.setFechaEvento(LocalDateTime.now());
		request.setLugar("Lugar");

		EntityObjeto entity = new EntityObjeto();
		entity.setId(1L);
		entity.setTitulo("Objeto");
		entity.setTipo(EnumTipoObjeto.PERDIDO);
		entity.setEstado(EnumEstadoObjeto.REGISTRADO);
		entity.setFechaRegistro(LocalDateTime.now());
		entity.setFechaActualizacion(LocalDateTime.now());
		when(businessObjeto.create(request)).thenReturn(entity);

		var response = objetoController.create(request);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
	}

	@Test
	void deleteReturnsNoContent() {
		doNothing().when(businessObjeto).delete(1L);

		var response = objetoController.delete(1L);

		assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
	}
}
