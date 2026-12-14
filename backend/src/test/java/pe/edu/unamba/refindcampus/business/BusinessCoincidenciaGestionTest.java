package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestCoincidenciaCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestCoincidenciaEstadoPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestCoincidenciaUpdate;
import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryCoincidencia;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@ExtendWith(MockitoExtension.class)
class BusinessCoincidenciaGestionTest {

	@Mock
	private RepositoryCoincidencia repositoryCoincidencia;

	@Mock
	private RepositoryObjeto repositoryObjeto;

	@InjectMocks
	private BusinessCoincidencia businessCoincidencia;

	@Test
	void getAllDelegatesFilters() {
		EntityCoincidencia entity = coincidencia(1L, EnumEstadoCoincidencia.SUGERIDA);
		when(repositoryCoincidencia.findAllByFilters(EnumEstadoCoincidencia.SUGERIDA, 2L, 3L))
				.thenReturn(List.of(entity));

		List<EntityCoincidencia> result = businessCoincidencia.getAll(EnumEstadoCoincidencia.SUGERIDA, 2L, 3L);

		assertEquals(List.of(entity), result);
	}

	@Test
	void getByIdReturnsCoincidenceWhenExists() {
		EntityCoincidencia entity = coincidencia(1L, EnumEstadoCoincidencia.SUGERIDA);
		when(repositoryCoincidencia.findById(1L)).thenReturn(Optional.of(entity));

		assertSame(entity, businessCoincidencia.getById(1L));
	}

	@Test
	void getByIdThrowsNotFoundWhenMissing() {
		when(repositoryCoincidencia.findById(99L)).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.getById(99L));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void createWithDuplicatedPairThrowsConflict() {
		when(repositoryCoincidencia.existsByObjetoPerdidoIdAndObjetoEncontradoId(1L, 2L)).thenReturn(true);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.create(requestCreate(1L, 2L, null)));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
		verify(repositoryCoincidencia, never()).save(any());
	}

	@Test
	void createWithMissingLostObjectThrowsNotFound() {
		when(repositoryCoincidencia.existsByObjetoPerdidoIdAndObjetoEncontradoId(1L, 2L)).thenReturn(false);
		when(repositoryObjeto.findById(1L)).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.create(requestCreate(1L, 2L, null)));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void createWithMissingFoundObjectThrowsNotFound() {
		when(repositoryCoincidencia.existsByObjetoPerdidoIdAndObjetoEncontradoId(1L, 2L)).thenReturn(false);
		when(repositoryObjeto.findById(1L)).thenReturn(Optional.of(objeto(1L, EnumTipoObjeto.PERDIDO)));
		when(repositoryObjeto.findById(2L)).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.create(requestCreate(1L, 2L, null)));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void createWithFoundObjectAsLostThrowsBadRequest() {
		when(repositoryCoincidencia.existsByObjetoPerdidoIdAndObjetoEncontradoId(1L, 2L)).thenReturn(false);
		when(repositoryObjeto.findById(1L)).thenReturn(Optional.of(objeto(1L, EnumTipoObjeto.ENCONTRADO)));
		when(repositoryObjeto.findById(2L)).thenReturn(Optional.of(objeto(2L, EnumTipoObjeto.ENCONTRADO)));

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.create(requestCreate(1L, 2L, null)));
		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
	}

	@Test
	void createWithLostObjectAsFoundThrowsBadRequest() {
		when(repositoryCoincidencia.existsByObjetoPerdidoIdAndObjetoEncontradoId(1L, 2L)).thenReturn(false);
		when(repositoryObjeto.findById(1L)).thenReturn(Optional.of(objeto(1L, EnumTipoObjeto.PERDIDO)));
		when(repositoryObjeto.findById(2L)).thenReturn(Optional.of(objeto(2L, EnumTipoObjeto.PERDIDO)));

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.create(requestCreate(1L, 2L, null)));
		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
	}

	@Test
	void createUsesZeroScoreAndSuggestsWhenScoreIsMissing() {
		when(repositoryCoincidencia.existsByObjetoPerdidoIdAndObjetoEncontradoId(1L, 2L)).thenReturn(false);
		when(repositoryObjeto.findById(1L)).thenReturn(Optional.of(objeto(1L, EnumTipoObjeto.PERDIDO)));
		when(repositoryObjeto.findById(2L)).thenReturn(Optional.of(objeto(2L, EnumTipoObjeto.ENCONTRADO)));
		when(repositoryCoincidencia.save(any(EntityCoincidencia.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		EntityCoincidencia result = businessCoincidencia.create(requestCreate(1L, 2L, null));

		assertEquals(new BigDecimal("0.00"), result.getPuntaje());
		assertEquals(EnumEstadoCoincidencia.SUGERIDA, result.getEstado());
		assertNotNull(result.getFechaDeteccion());
		assertEquals(1L, result.getObjetoPerdidoId());
		assertEquals(2L, result.getObjetoEncontradoId());
	}

	@Test
	void createKeepsProvidedScore() {
		when(repositoryCoincidencia.existsByObjetoPerdidoIdAndObjetoEncontradoId(1L, 2L)).thenReturn(false);
		when(repositoryObjeto.findById(1L)).thenReturn(Optional.of(objeto(1L, EnumTipoObjeto.PERDIDO)));
		when(repositoryObjeto.findById(2L)).thenReturn(Optional.of(objeto(2L, EnumTipoObjeto.ENCONTRADO)));
		when(repositoryCoincidencia.save(any(EntityCoincidencia.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		EntityCoincidencia result = businessCoincidencia.create(requestCreate(1L, 2L, new BigDecimal("87.50")));

		assertEquals(new BigDecimal("87.50"), result.getPuntaje());
	}

	@Test
	void updateConfirmedSetsResolutionDateAndScore() {
		EntityCoincidencia entity = coincidencia(1L, EnumEstadoCoincidencia.SUGERIDA);
		when(repositoryCoincidencia.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCoincidencia.save(any(EntityCoincidencia.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		RequestCoincidenciaUpdate request = new RequestCoincidenciaUpdate();
		request.setEstado(EnumEstadoCoincidencia.CONFIRMADA);
		request.setPuntaje(new BigDecimal("95.00"));

		EntityCoincidencia result = businessCoincidencia.update(1L, request);

		assertEquals(EnumEstadoCoincidencia.CONFIRMADA, result.getEstado());
		assertEquals(new BigDecimal("95.00"), result.getPuntaje());
		assertNotNull(result.getFechaResolucion());
	}

	@Test
	void updateRejectedKeepsExistingResolutionDate() {
		EntityCoincidencia entity = coincidencia(1L, EnumEstadoCoincidencia.SUGERIDA);
		LocalDateTime previous = LocalDateTime.of(2026, 1, 10, 8, 30);
		entity.setFechaResolucion(previous);
		when(repositoryCoincidencia.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCoincidencia.save(any(EntityCoincidencia.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		RequestCoincidenciaUpdate request = new RequestCoincidenciaUpdate();
		request.setEstado(EnumEstadoCoincidencia.RECHAZADA);

		EntityCoincidencia result = businessCoincidencia.update(1L, request);

		assertEquals(EnumEstadoCoincidencia.RECHAZADA, result.getEstado());
		assertEquals(previous, result.getFechaResolucion());
	}

	@Test
	void updateWithSameStateIsAllowed() {
		EntityCoincidencia entity = coincidencia(1L, EnumEstadoCoincidencia.SUGERIDA);
		when(repositoryCoincidencia.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCoincidencia.save(any(EntityCoincidencia.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		RequestCoincidenciaUpdate request = new RequestCoincidenciaUpdate();
		request.setEstado(EnumEstadoCoincidencia.SUGERIDA);

		EntityCoincidencia result = businessCoincidencia.update(1L, request);

		assertEquals(EnumEstadoCoincidencia.SUGERIDA, result.getEstado());
		assertEquals(null, result.getFechaResolucion());
	}

	@Test
	void updateWithInvalidTransitionThrowsConflict() {
		EntityCoincidencia entity = coincidencia(1L, EnumEstadoCoincidencia.CONFIRMADA);
		when(repositoryCoincidencia.findById(1L)).thenReturn(Optional.of(entity));
		RequestCoincidenciaUpdate request = new RequestCoincidenciaUpdate();
		request.setEstado(EnumEstadoCoincidencia.SUGERIDA);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.update(1L, request));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
		verify(repositoryCoincidencia, never()).save(any());
	}

	@Test
	void updateMissingCoincidenceThrowsNotFound() {
		when(repositoryCoincidencia.findById(99L)).thenReturn(Optional.empty());
		RequestCoincidenciaUpdate request = new RequestCoincidenciaUpdate();
		request.setEstado(EnumEstadoCoincidencia.CONFIRMADA);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.update(99L, request));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void updateEstadoConfirmedSetsResolutionDate() {
		EntityCoincidencia entity = coincidencia(1L, EnumEstadoCoincidencia.SUGERIDA);
		when(repositoryCoincidencia.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCoincidencia.save(any(EntityCoincidencia.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		RequestCoincidenciaEstadoPatch request = new RequestCoincidenciaEstadoPatch();
		request.setEstado(EnumEstadoCoincidencia.CONFIRMADA);

		EntityCoincidencia result = businessCoincidencia.updateEstado(1L, request);

		assertEquals(EnumEstadoCoincidencia.CONFIRMADA, result.getEstado());
		assertNotNull(result.getFechaResolucion());
	}

	@Test
	void updateEstadoRejectedKeepsExistingResolutionDate() {
		EntityCoincidencia entity = coincidencia(1L, EnumEstadoCoincidencia.SUGERIDA);
		LocalDateTime previous = LocalDateTime.of(2026, 2, 20, 17, 45);
		entity.setFechaResolucion(previous);
		when(repositoryCoincidencia.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryCoincidencia.save(any(EntityCoincidencia.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		RequestCoincidenciaEstadoPatch request = new RequestCoincidenciaEstadoPatch();
		request.setEstado(EnumEstadoCoincidencia.RECHAZADA);

		EntityCoincidencia result = businessCoincidencia.updateEstado(1L, request);

		assertEquals(EnumEstadoCoincidencia.RECHAZADA, result.getEstado());
		assertEquals(previous, result.getFechaResolucion());
	}

	@Test
	void deleteRemovesExistingCoincidence() {
		EntityCoincidencia entity = coincidencia(1L, EnumEstadoCoincidencia.SUGERIDA);
		when(repositoryCoincidencia.findById(1L)).thenReturn(Optional.of(entity));

		businessCoincidencia.delete(1L);

		verify(repositoryCoincidencia).delete(entity);
	}

	@Test
	void deleteMissingCoincidenceThrowsNotFound() {
		when(repositoryCoincidencia.findById(99L)).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.delete(99L));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	private RequestCoincidenciaCreate requestCreate(Long perdidoId, Long encontradoId, BigDecimal puntaje) {
		RequestCoincidenciaCreate request = new RequestCoincidenciaCreate();
		request.setObjetoPerdidoId(perdidoId);
		request.setObjetoEncontradoId(encontradoId);
		request.setPuntaje(puntaje);
		return request;
	}

	private EntityCoincidencia coincidencia(Long id, EnumEstadoCoincidencia estado) {
		EntityCoincidencia entity = new EntityCoincidencia();
		entity.setId(id);
		entity.setEstado(estado);
		return entity;
	}

	private EntityObjeto objeto(Long id, EnumTipoObjeto tipo) {
		EntityObjeto entity = new EntityObjeto();
		entity.setId(id);
		entity.setTipo(tipo);
		return entity;
	}
}
