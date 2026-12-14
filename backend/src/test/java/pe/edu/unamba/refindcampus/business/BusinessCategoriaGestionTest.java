package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaUpdate;
import pe.edu.unamba.refindcampus.entity.EntityCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;

@ExtendWith(MockitoExtension.class)
class BusinessCategoriaGestionTest {

	@Mock
	private RepositoryCategoria repositoryCategoria;

	@Mock
	private RepositoryObjeto repositoryObjeto;

	@InjectMocks
	private BusinessCategoria businessCategoria;

	@Test
	void getAllReturnsRepositoryCategories() {
		EntityCategoria entity = categoria(1L, "Libros");
		when(repositoryCategoria.findAll()).thenReturn(List.of(entity));

		List<EntityCategoria> result = businessCategoria.getAll();

		assertEquals(List.of(entity), result);
	}

	@Test
	void getByIdReturnsCategoryWhenExists() {
		EntityCategoria entity = categoria(1L, "Libros");
		when(repositoryCategoria.findById(1L)).thenReturn(Optional.of(entity));

		assertSame(entity, businessCategoria.getById(1L));
	}

	@Test
	void getByIdThrowsNotFoundWhenMissing() {
		when(repositoryCategoria.findById(99L)).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCategoria.getById(99L));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void createTrimsNameAndDefaultsActivoToTrue() {
		RequestCategoriaCreate request = new RequestCategoriaCreate();
		request.setNombre("  Libros  ");
		request.setDescripcion("Descripcion");
		request.setActivo(null);
		when(repositoryCategoria.existsByNombre("  Libros  ")).thenReturn(false);
		when(repositoryCategoria.save(any(EntityCategoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

		EntityCategoria result = businessCategoria.create(request);

		assertEquals("Libros", result.getNombre());
		assertEquals("Descripcion", result.getDescripcion());
		assertTrue(result.getActivo());
		assertNotNull(result.getFechaCreacion());
		verify(repositoryCategoria).save(result);
	}

	@Test
	void createKeepsActivoFalseWhenProvided() {
		RequestCategoriaCreate request = new RequestCategoriaCreate();
		request.setNombre("Cuadernos");
		request.setActivo(false);
		when(repositoryCategoria.existsByNombre("Cuadernos")).thenReturn(false);
		when(repositoryCategoria.save(any(EntityCategoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

		EntityCategoria result = businessCategoria.create(request);

		assertFalse(result.getActivo());
		verify(repositoryCategoria).save(result);
	}

	@Test
	void updateWithSameNameSkipsDuplicateCheck() {
		EntityCategoria entity = categoria(1L, "Libros");
		RequestCategoriaUpdate request = new RequestCategoriaUpdate();
		request.setNombre("Libros");
		request.setDescripcion("Nueva descripcion");
		request.setActivo(false);
		when(repositoryCategoria.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCategoria.save(any(EntityCategoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

		EntityCategoria result = businessCategoria.update(1L, request);

		assertEquals("Libros", result.getNombre());
		assertEquals("Nueva descripcion", result.getDescripcion());
		assertFalse(result.getActivo());
		verify(repositoryCategoria, never()).existsByNombre(anyString());
	}

	@Test
	void updateWithNewAvailableNameSavesTrimmedName() {
		EntityCategoria entity = categoria(1L, "Libros");
		RequestCategoriaUpdate request = new RequestCategoriaUpdate();
		request.setNombre("  Cuadernos  ");
		request.setDescripcion("Descripcion actualizada");
		request.setActivo(true);
		when(repositoryCategoria.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCategoria.existsByNombre("  Cuadernos  ")).thenReturn(false);
		when(repositoryCategoria.save(any(EntityCategoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

		EntityCategoria result = businessCategoria.update(1L, request);

		assertEquals("Cuadernos", result.getNombre());
		verify(repositoryCategoria).save(result);
	}

	@Test
	void updateWithDuplicatedNameThrowsConflict() {
		EntityCategoria entity = categoria(1L, "Libros");
		RequestCategoriaUpdate request = new RequestCategoriaUpdate();
		request.setNombre("Cuadernos");
		request.setActivo(true);
		when(repositoryCategoria.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCategoria.existsByNombre("Cuadernos")).thenReturn(true);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCategoria.update(1L, request));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
		verify(repositoryCategoria, never()).save(any());
	}

	@Test
	void patchUpdatesAllProvidedFields() {
		EntityCategoria entity = categoria(1L, "Libros");
		entity.setDescripcion("Vieja");
		entity.setActivo(true);
		RequestCategoriaPatch request = new RequestCategoriaPatch();
		request.setNombre("  Cuadernos  ");
		request.setDescripcion("Nueva");
		request.setActivo(false);
		when(repositoryCategoria.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCategoria.existsByNombre("  Cuadernos  ")).thenReturn(false);
		when(repositoryCategoria.save(any(EntityCategoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

		EntityCategoria result = businessCategoria.patch(1L, request);

		assertEquals("Cuadernos", result.getNombre());
		assertEquals("Nueva", result.getDescripcion());
		assertFalse(result.getActivo());
	}

	@Test
	void patchWithOnlyDescripcionAndActivoSkipsNameValidation() {
		EntityCategoria entity = categoria(1L, "Libros");
		RequestCategoriaPatch request = new RequestCategoriaPatch();
		request.setDescripcion("Nueva");
		request.setActivo(false);
		when(repositoryCategoria.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCategoria.save(any(EntityCategoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

		EntityCategoria result = businessCategoria.patch(1L, request);

		assertEquals("Libros", result.getNombre());
		assertEquals("Nueva", result.getDescripcion());
		assertFalse(result.getActivo());
		verify(repositoryCategoria, never()).existsByNombre(anyString());
	}

	@Test
	void patchWithSameNameSkipsDuplicateCheck() {
		EntityCategoria entity = categoria(1L, "Libros");
		RequestCategoriaPatch request = new RequestCategoriaPatch();
		request.setNombre("Libros");
		when(repositoryCategoria.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCategoria.save(any(EntityCategoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

		EntityCategoria result = businessCategoria.patch(1L, request);

		assertEquals("Libros", result.getNombre());
		verify(repositoryCategoria, never()).existsByNombre(anyString());
	}

	@Test
	void patchWithDuplicatedNameThrowsConflict() {
		EntityCategoria entity = categoria(1L, "Libros");
		RequestCategoriaPatch request = new RequestCategoriaPatch();
		request.setNombre("Cuadernos");
		when(repositoryCategoria.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCategoria.existsByNombre("Cuadernos")).thenReturn(true);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCategoria.patch(1L, request));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
		verify(repositoryCategoria, never()).save(any());
	}

	@Test
	void patchThrowsNotFoundWhenCategoryDoesNotExist() {
		RequestCategoriaPatch request = new RequestCategoriaPatch();
		request.setDescripcion("Nueva");
		when(repositoryCategoria.findById(99L)).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCategoria.patch(99L, request));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	private EntityCategoria categoria(Long id, String nombre) {
		EntityCategoria entity = new EntityCategoria();
		entity.setId(id);
		entity.setNombre(nombre);
		return entity;
	}
}
