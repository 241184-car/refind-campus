package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestObjetoCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoUpdate;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.dto.notification.ObjetoPerdidoNotificacion;
import pe.edu.unamba.refindcampus.event.ObjetoPerdidoCreadoEvent;
import pe.edu.unamba.refindcampus.repository.RepositoryCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryCoincidencia;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryReclamacion;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@ExtendWith(MockitoExtension.class)
class BusinessObjetoTest {

	private final Jwt jwt = Jwt.withTokenValue("fixture").header("alg", "none").subject("estudiante").build();
	private final JwtAuthenticationToken student = new JwtAuthenticationToken(jwt, List.of());
	private final JwtAuthenticationToken admin = new JwtAuthenticationToken(jwt,
			List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

	@Mock
	private RepositoryObjeto repositoryObjeto;

	@Mock
	private RepositoryCategoria repositoryCategoria;

	@Mock
	private RepositoryUsuario repositoryUsuario;

	@Mock
	private RepositoryCoincidencia repositoryCoincidencia;

	@Mock
	private RepositoryReclamacion repositoryReclamacion;

	@Mock
	private BusinessUsuario businessUsuario;

	@Mock
	private ApplicationEventPublisher eventPublisher;

	@Mock
	private TransactionTemplate transactions;

	@InjectMocks
	private BusinessObjeto businessObjeto;

	@Test
	void createWithUnknownCategoryThrowsNotFound() {
		when(repositoryCategoria.existsById(99L)).thenReturn(false);

		RequestObjetoCreate request = new RequestObjetoCreate();
		request.setTitulo("Objeto");
		request.setDescripcion("Descripcion");
		request.setTipo(EnumTipoObjeto.PERDIDO);
		request.setCategoriaId(99L);
		request.setFechaEvento(java.time.LocalDateTime.now());
		request.setLugar("Lugar");
		request.setEstado(EnumEstadoObjeto.REGISTRADO);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessObjeto.create(request, student));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void createWithoutIdentityReturnsUnauthorized() {
		RequestObjetoCreate request = new RequestObjetoCreate();
		request.setTitulo("Objeto");
		request.setDescripcion("Descripcion");
		request.setTipo(EnumTipoObjeto.PERDIDO);
		request.setCategoriaId(1L);
		request.setFechaEvento(java.time.LocalDateTime.now());
		request.setLugar("Lugar");

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessObjeto.create(request, null));
		assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
	}

	@Test
	void createPerdidoPublishesNotificationEvent() {
		executeTransaction();
		when(repositoryCategoria.existsById(1L)).thenReturn(true);
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario(23L));

		EntityObjeto saved = new EntityObjeto();
		saved.setId(10L);
		saved.setTipo(EnumTipoObjeto.PERDIDO);
		when(repositoryObjeto.save(any())).thenReturn(saved);

		RequestObjetoCreate request = new RequestObjetoCreate();
		request.setTitulo("Objeto");
		request.setDescripcion("Descripcion");
		request.setTipo(EnumTipoObjeto.PERDIDO);
		request.setCategoriaId(1L);
		request.setFechaEvento(java.time.LocalDateTime.now());
		request.setLugar("Lugar");

		EntityObjeto result = businessObjeto.create(request, student);

		assertEquals(10L, result.getId());
		verify(repositoryObjeto).save(argThat(objeto -> objeto.getUsuarioId().equals(23L)
				&& objeto.getEstado() == EnumEstadoObjeto.REGISTRADO));
		verify(eventPublisher).publishEvent(new ObjetoPerdidoCreadoEvent(ObjetoPerdidoNotificacion.from(saved)));
	}

	@Test
	void createEncontradoDoesNotPublishNotificationEvent() {
		executeTransaction();
		when(repositoryCategoria.existsById(1L)).thenReturn(true);
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario(23L));

		EntityObjeto saved = new EntityObjeto();
		saved.setId(11L);
		saved.setTipo(EnumTipoObjeto.ENCONTRADO);
		when(repositoryObjeto.save(any())).thenReturn(saved);

		RequestObjetoCreate request = new RequestObjetoCreate();
		request.setTitulo("Objeto");
		request.setDescripcion("Descripcion");
		request.setTipo(EnumTipoObjeto.ENCONTRADO);
		request.setCategoriaId(1L);
		request.setFechaEvento(java.time.LocalDateTime.now());
		request.setLugar("Lugar");

		businessObjeto.create(request, student);

		verify(eventPublisher, never()).publishEvent(any());
	}

	@Test
	void studentCannotWriteAnotherStudentsObject() {
		EntityObjeto object = objeto();
		when(repositoryObjeto.findByIdForUpdate(10L)).thenReturn(Optional.of(object));
		when(repositoryUsuario.findByKeycloakId("estudiante")).thenReturn(Optional.of(usuario(99L)));

		assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
				() -> businessObjeto.update(10L, new RequestObjetoUpdate(), student)).getStatusCode());
		assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
				() -> businessObjeto.patch(10L, new RequestObjetoPatch(), student)).getStatusCode());
		assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
				() -> businessObjeto.delete(10L, student)).getStatusCode());
		assertEquals(23L, object.getUsuarioId());
		verify(repositoryObjeto, never()).save(any());
		verify(repositoryObjeto, never()).delete(any());
	}

	@Test
	void ownUpdateAndAdminPatchPreserveTheOwner() {
		EntityObjeto object = objeto();
		when(repositoryObjeto.findByIdForUpdate(10L)).thenReturn(Optional.of(object));
		when(repositoryUsuario.findByKeycloakId("estudiante")).thenReturn(Optional.of(usuario(23L)));
		when(repositoryCategoria.existsById(1L)).thenReturn(true);
		when(repositoryObjeto.save(object)).thenReturn(object);

		RequestObjetoUpdate update = new RequestObjetoUpdate();
		update.setTitulo("Nuevo título");
		update.setDescripcion("Descripción");
		update.setTipo(EnumTipoObjeto.PERDIDO);
		update.setCategoriaId(1L);
		update.setLugar("Campus");
		assertEquals(23L, businessObjeto.update(10L, update, student).getUsuarioId());

		RequestObjetoPatch patch = new RequestObjetoPatch();
		patch.setEstado(EnumEstadoObjeto.CERRADO);
		assertEquals(23L, businessObjeto.patch(10L, patch, admin).getUsuarioId());
		assertEquals(EnumEstadoObjeto.CERRADO, object.getEstado());
	}

	@Test
	void protectedStatusCannotBeAssignedThroughObjectPatch() {
		EntityObjeto object = objeto();
		when(repositoryObjeto.findByIdForUpdate(10L)).thenReturn(Optional.of(object));
		when(repositoryUsuario.findByKeycloakId("estudiante")).thenReturn(Optional.of(usuario(23L)));
		RequestObjetoPatch patch = new RequestObjetoPatch();
		patch.setEstado(EnumEstadoObjeto.RECLAMADO);

		assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
				() -> businessObjeto.patch(10L, patch, student)).getStatusCode());
		assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
				() -> businessObjeto.patch(10L, patch, admin)).getStatusCode());
		assertEquals(EnumEstadoObjeto.REGISTRADO, object.getEstado());
		verify(repositoryObjeto, never()).save(any());
	}

	@Test
	void adminCannotDeleteAnObjectWithClaimHistory() {
		EntityObjeto object = objeto();
		when(repositoryObjeto.findByIdForUpdate(10L)).thenReturn(Optional.of(object));
		when(repositoryReclamacion.existsByObjetoId(10L)).thenReturn(true);

		assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
				() -> businessObjeto.delete(10L, admin)).getStatusCode());
		verify(repositoryObjeto, never()).delete(any());
	}

	@Test
	void ownerCanDeleteAnObjectWithoutHistory() {
		EntityObjeto object = objeto();
		when(repositoryObjeto.findByIdForUpdate(10L)).thenReturn(Optional.of(object));
		when(repositoryUsuario.findByKeycloakId("estudiante")).thenReturn(Optional.of(usuario(23L)));

		businessObjeto.delete(10L, student);

		verify(repositoryObjeto).delete(object);
	}

	private EntityUsuario usuario(long id) {
		EntityUsuario usuario = new EntityUsuario();
		usuario.setId(id);
		return usuario;
	}

	private void executeTransaction() {
		when(transactions.<EntityObjeto>execute(any())).thenAnswer(invocation ->
				invocation.<TransactionCallback<EntityObjeto>>getArgument(0).doInTransaction(null));
	}

	private EntityObjeto objeto() {
		EntityObjeto object = new EntityObjeto();
		object.setId(10L);
		object.setUsuarioId(23L);
		object.setTipo(EnumTipoObjeto.PERDIDO);
		object.setEstado(EnumEstadoObjeto.REGISTRADO);
		return object;
	}
}
