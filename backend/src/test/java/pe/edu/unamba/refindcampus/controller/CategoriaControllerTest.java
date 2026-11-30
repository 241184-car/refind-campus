package pe.edu.unamba.refindcampus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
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

import pe.edu.unamba.refindcampus.business.BusinessCategoria;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaCreate;
import pe.edu.unamba.refindcampus.dto.response.ResponseCategoria;
import pe.edu.unamba.refindcampus.entity.EntityCategoria;

@ExtendWith(MockitoExtension.class)
class CategoriaControllerTest {

	@Mock
	private BusinessCategoria businessCategoria;

	@InjectMocks
	private CategoriaController categoriaController;

	@Test
	void getAllReturnsOk() {
		when(businessCategoria.getAll()).thenReturn(List.of());

		var response = categoriaController.getAll();

		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void getByIdReturnsOk() {
		EntityCategoria entity = new EntityCategoria();
		entity.setId(1L);
		entity.setNombre("Categoria");
		entity.setActivo(true);
		entity.setFechaCreacion(LocalDateTime.now());
		when(businessCategoria.getById(1L)).thenReturn(entity);

		var response = categoriaController.getById(1L);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("Categoria", response.getBody().getNombre());
	}

	@Test
	void getByIdNotFoundThrows() {
		when(businessCategoria.getById(99L))
				.thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

		assertThrows(ResponseStatusException.class, () -> categoriaController.getById(99L));
	}

	@Test
	void createReturnsCreated() {
		RequestCategoriaCreate request = new RequestCategoriaCreate();
		request.setNombre("Categoria");
		request.setActivo(true);

		EntityCategoria entity = new EntityCategoria();
		entity.setId(1L);
		entity.setNombre("Categoria");
		entity.setActivo(true);
		entity.setFechaCreacion(LocalDateTime.now());
		when(businessCategoria.create(request)).thenReturn(entity);

		var response = categoriaController.create(request);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
	}

	@Test
	void deleteReturnsNoContent() {
		doNothing().when(businessCategoria).delete(1L);

		var response = categoriaController.delete(1L);

		assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
	}

	@Test
	void deleteConflictThrows() {
		doThrow(new ResponseStatusException(HttpStatus.CONFLICT)).when(businessCategoria).delete(1L);

		assertThrows(ResponseStatusException.class, () -> categoriaController.delete(1L));
	}
}
