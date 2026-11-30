package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaCreate;
import pe.edu.unamba.refindcampus.entity.EntityCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;

@ExtendWith(MockitoExtension.class)
class BusinessCategoriaTest {

	@Mock
	private RepositoryCategoria repositoryCategoria;

	@Mock
	private RepositoryObjeto repositoryObjeto;

	@InjectMocks
	private BusinessCategoria businessCategoria;

	@Test
	void createDuplicateNameThrowsConflict() {
		when(repositoryCategoria.existsByNombre("Categoria")).thenReturn(true);

		RequestCategoriaCreate request = new RequestCategoriaCreate();
		request.setNombre("Categoria");
		request.setActivo(true);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCategoria.create(request));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	@Test
	void deleteCategoryWithObjectsThrowsConflict() {
		EntityCategoria entity = new EntityCategoria();
		entity.setId(1L);
		entity.setNombre("Categoria");
		when(repositoryCategoria.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryObjeto.countByCategoriaId(1L)).thenReturn(2L);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCategoria.delete(1L));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	@Test
	void deleteCategoryWithoutObjectsDeletes() {
		EntityCategoria entity = new EntityCategoria();
		entity.setId(1L);
		entity.setNombre("Categoria");
		when(repositoryCategoria.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryObjeto.countByCategoriaId(1L)).thenReturn(0L);

		businessCategoria.delete(1L);

		verify(repositoryCategoria).delete(entity);
	}
}
