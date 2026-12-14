package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionResolver;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryReclamacion;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@ExtendWith(MockitoExtension.class)
class BusinessReclamacionGestionTest {

	@Mock
	private RepositoryReclamacion repositoryReclamacion;

	@Mock
	private RepositoryObjeto repositoryObjeto;

	@Mock
	private RepositoryUsuario repositoryUsuario;

	@Mock
	private BusinessUsuario businessUsuario;

	@Mock
	private Jwt jwt;

	@InjectMocks
	private BusinessReclamacion businessReclamacion;

	@Test
	void getAllAsAdminKeepsRequestedUserFilter() {
		when(businessUsuario.isAdmin(jwt)).thenReturn(true);
		EntityReclamacion entity = reclamacion(1L, 5L, EnumEstadoReclamacion.PENDIENTE);
		when(repositoryReclamacion.findAllByFilters(EnumEstadoReclamacion.PENDIENTE, 5L, 9L))
				.thenReturn(List.of(entity));

		List<EntityReclamacion> result = businessReclamacion.getAll(
				EnumEstadoReclamacion.PENDIENTE, 5L, 9L, jwt);

		assertEquals(List.of(entity), result);
	}

	@Test
	void getAllAsStudentForcesOwnUserFilter() {
		EntityUsuario usuario = usuario(3L);
		when(businessUsuario.isAdmin(jwt)).thenReturn(false);
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario);
		when(repositoryReclamacion.findAllByFilters(null, 3L, null)).thenReturn(List.of());

		businessReclamacion.getAll(null, 99L, null, jwt);

		verify(repositoryReclamacion).findAllByFilters(null, 3L, null);
	}

	@Test
	void getByUsuarioAllowsAdminToQueryAnotherUser() {
		when(businessUsuario.isAdmin(jwt)).thenReturn(true);
		when(repositoryReclamacion.findAllByFilters(null, 5L, null)).thenReturn(List.of());

		businessReclamacion.getByUsuario(5L, jwt);

		verify(repositoryReclamacion).findAllByFilters(null, 5L, null);
	}

	@Test
	void getByUsuarioAllowsOwner() {
		EntityUsuario usuario = usuario(3L);
		when(businessUsuario.isAdmin(jwt)).thenReturn(false);
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario);
		when(repositoryReclamacion.findAllByFilters(null, 3L, null)).thenReturn(List.of());

		businessReclamacion.getByUsuario(3L, jwt);

		verify(repositoryReclamacion).findAllByFilters(null, 3L, null);
	}

	@Test
	void getByObjetoDelegatesFilter() {
		when(repositoryReclamacion.findAllByFilters(null, null, 8L)).thenReturn(List.of());

		businessReclamacion.getByObjeto(8L);

		verify(repositoryReclamacion).findAllByFilters(null, null, 8L);
	}

	@Test
	void getByIdReturnsOwnClaim() {
		EntityReclamacion entity = reclamacion(1L, 3L, EnumEstadoReclamacion.PENDIENTE);
		when(repositoryReclamacion.findById(1L)).thenReturn(Optional.of(entity));
		when(businessUsuario.isAdmin(jwt)).thenReturn(false);
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario(3L));

		assertSame(entity, businessReclamacion.getById(1L, jwt));
	}

	@Test
	void getByIdAllowsAdmin() {
		EntityReclamacion entity = reclamacion(1L, 3L, EnumEstadoReclamacion.PENDIENTE);
		when(repositoryReclamacion.findById(1L)).thenReturn(Optional.of(entity));
		when(businessUsuario.isAdmin(jwt)).thenReturn(true);

		assertSame(entity, businessReclamacion.getById(1L, jwt));
	}

	@Test
	void getByIdRejectsOtherUserClaim() {
		EntityReclamacion entity = reclamacion(1L, 5L, EnumEstadoReclamacion.PENDIENTE);
		when(repositoryReclamacion.findById(1L)).thenReturn(Optional.of(entity));
		when(businessUsuario.isAdmin(jwt)).thenReturn(false);
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario(3L));

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.getById(1L, jwt));
		assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
	}

	@Test
	void getByIdMissingClaimThrowsNotFound() {
		when(repositoryReclamacion.findById(99L)).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.getById(99L, jwt));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void createSavesPendingClaimWithTrimmedMessage() {
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario(3L));
		when(repositoryObjeto.existsById(8L)).thenReturn(true);
		when(repositoryUsuario.existsById(3L)).thenReturn(true);
		when(repositoryReclamacion.existsByObjetoIdAndUsuarioId(8L, 3L)).thenReturn(false);
		when(repositoryObjeto.findById(8L)).thenReturn(Optional.of(objeto(8L, EnumEstadoObjeto.REGISTRADO)));
		when(repositoryReclamacion.save(any(EntityReclamacion.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		RequestReclamacionCreate request = requestCreate(8L, "  Es mi mochila  ");

		EntityReclamacion result = businessReclamacion.create(request, jwt);

		assertEquals(8L, result.getObjetoId());
		assertEquals(3L, result.getUsuarioId());
		assertEquals("Es mi mochila", result.getMensaje());
		assertEquals(EnumEstadoReclamacion.PENDIENTE, result.getEstado());
		assertNotNull(result.getFechaReclamacion());
	}

	@Test
	void createWithMissingObjectThrowsNotFound() {
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario(3L));
		when(repositoryObjeto.existsById(8L)).thenReturn(false);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.create(requestCreate(8L, "Mensaje"), jwt));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
		verify(repositoryReclamacion, never()).save(any());
	}

	@Test
	void createWithMissingUserThrowsNotFound() {
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario(3L));
		when(repositoryObjeto.existsById(8L)).thenReturn(true);
		when(repositoryUsuario.existsById(3L)).thenReturn(false);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.create(requestCreate(8L, "Mensaje"), jwt));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void createDuplicatedClaimThrowsConflict() {
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario(3L));
		when(repositoryObjeto.existsById(8L)).thenReturn(true);
		when(repositoryUsuario.existsById(3L)).thenReturn(true);
		when(repositoryReclamacion.existsByObjetoIdAndUsuarioId(8L, 3L)).thenReturn(true);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.create(requestCreate(8L, "Mensaje"), jwt));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	@Test
	void createAlreadyClaimedObjectThrowsConflict() {
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario(3L));
		when(repositoryObjeto.existsById(8L)).thenReturn(true);
		when(repositoryUsuario.existsById(3L)).thenReturn(true);
		when(repositoryReclamacion.existsByObjetoIdAndUsuarioId(8L, 3L)).thenReturn(false);
		when(repositoryObjeto.findById(8L)).thenReturn(Optional.of(objeto(8L, EnumEstadoObjeto.RECLAMADO)));

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.create(requestCreate(8L, "Mensaje"), jwt));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	@Test
	void createClosedObjectThrowsConflict() {
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario(3L));
		when(repositoryObjeto.existsById(8L)).thenReturn(true);
		when(repositoryUsuario.existsById(3L)).thenReturn(true);
		when(repositoryReclamacion.existsByObjetoIdAndUsuarioId(8L, 3L)).thenReturn(false);
		when(repositoryObjeto.findById(8L)).thenReturn(Optional.of(objeto(8L, EnumEstadoObjeto.CERRADO)));

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.create(requestCreate(8L, "Mensaje"), jwt));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	@Test
	void resolverApprovedMarksObjectAsClaimed() {
		EntityReclamacion entity = reclamacion(1L, 3L, EnumEstadoReclamacion.PENDIENTE);
		entity.setObjetoId(8L);
		EntityObjeto objeto = objeto(8L, EnumEstadoObjeto.REGISTRADO);
		when(repositoryReclamacion.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryObjeto.findById(8L)).thenReturn(Optional.of(objeto));
		when(repositoryObjeto.save(any(EntityObjeto.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(repositoryReclamacion.save(any(EntityReclamacion.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		RequestReclamacionResolver request = resolverRequest(EnumEstadoReclamacion.APROBADA, "Aprobada");

		EntityReclamacion result = businessReclamacion.resolver(1L, request);

		assertEquals(EnumEstadoReclamacion.APROBADA, result.getEstado());
		assertEquals("Aprobada", result.getObservacionResolucion());
		assertNotNull(result.getFechaResolucion());
		assertEquals(EnumEstadoObjeto.RECLAMADO, objeto.getEstado());
		verify(repositoryObjeto).save(objeto);
	}

	@Test
	void resolverRejectedDoesNotTouchObject() {
		EntityReclamacion entity = reclamacion(1L, 3L, EnumEstadoReclamacion.PENDIENTE);
		when(repositoryReclamacion.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryReclamacion.save(any(EntityReclamacion.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		RequestReclamacionResolver request = resolverRequest(EnumEstadoReclamacion.RECHAZADA, "Rechazada");

		EntityReclamacion result = businessReclamacion.resolver(1L, request);

		assertEquals(EnumEstadoReclamacion.RECHAZADA, result.getEstado());
		verifyNoInteractions(repositoryObjeto);
	}

	@Test
	void resolverWithInvalidStateThrowsBadRequest() {
		EntityReclamacion entity = reclamacion(1L, 3L, EnumEstadoReclamacion.PENDIENTE);
		when(repositoryReclamacion.findById(1L)).thenReturn(Optional.of(entity));
		RequestReclamacionResolver request = resolverRequest(EnumEstadoReclamacion.PENDIENTE, null);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.resolver(1L, request));
		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
	}

	@Test
	void resolverMissingClaimThrowsNotFound() {
		when(repositoryReclamacion.findById(99L)).thenReturn(Optional.empty());
		RequestReclamacionResolver request = resolverRequest(EnumEstadoReclamacion.APROBADA, null);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.resolver(99L, request));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void deletePendingClaimRemovesIt() {
		EntityReclamacion entity = reclamacion(1L, 3L, EnumEstadoReclamacion.PENDIENTE);
		when(repositoryReclamacion.findById(1L)).thenReturn(Optional.of(entity));

		businessReclamacion.delete(1L);

		verify(repositoryReclamacion).delete(entity);
	}

	@Test
	void deleteResolvedClaimThrowsConflict() {
		EntityReclamacion entity = reclamacion(1L, 3L, EnumEstadoReclamacion.APROBADA);
		when(repositoryReclamacion.findById(1L)).thenReturn(Optional.of(entity));

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.delete(1L));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
		verify(repositoryReclamacion, never()).delete(any());
	}

	@Test
	void deleteMissingClaimThrowsNotFound() {
		when(repositoryReclamacion.findById(99L)).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.delete(99L));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	private RequestReclamacionCreate requestCreate(Long objetoId, String mensaje) {
		RequestReclamacionCreate request = new RequestReclamacionCreate();
		request.setObjetoId(objetoId);
		request.setMensaje(mensaje);
		return request;
	}

	private RequestReclamacionResolver resolverRequest(EnumEstadoReclamacion estado, String observacion) {
		RequestReclamacionResolver request = new RequestReclamacionResolver();
		request.setEstado(estado);
		request.setObservacionResolucion(observacion);
		return request;
	}

	private EntityReclamacion reclamacion(Long id, Long usuarioId, EnumEstadoReclamacion estado) {
		EntityReclamacion entity = new EntityReclamacion();
		entity.setId(id);
		entity.setUsuarioId(usuarioId);
		entity.setEstado(estado);
		return entity;
	}

	private EntityObjeto objeto(Long id, EnumEstadoObjeto estado) {
		EntityObjeto entity = new EntityObjeto();
		entity.setId(id);
		entity.setEstado(estado);
		return entity;
	}

	private EntityUsuario usuario(Long id) {
		EntityUsuario entity = new EntityUsuario();
		entity.setId(id);
		return entity;
	}
}
