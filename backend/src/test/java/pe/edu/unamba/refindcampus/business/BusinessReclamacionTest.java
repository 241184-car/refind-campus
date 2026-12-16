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
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionResolver;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryReclamacion;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@ExtendWith(MockitoExtension.class)
class BusinessReclamacionTest {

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
	void estudianteSoloPuedeConsultarSusReclamaciones() {
		EntityUsuario usuario = new EntityUsuario();
		usuario.setId(1L);
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario);
		EntityReclamacion ajena = new EntityReclamacion();
		ajena.setUsuarioId(2L);
		when(repositoryReclamacion.findById(9L)).thenReturn(Optional.of(ajena));

		businessReclamacion.getAll(null, 2L, null, jwt);
		verify(repositoryReclamacion).findAllByFilters(null, 1L, null);
		assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.getById(9L, jwt)).getStatusCode());
		assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.getByUsuario(2L, jwt)).getStatusCode());
	}

	@Test
	void createDuplicateThrowsConflict() {
		when(repositoryObjeto.existsById(1L)).thenReturn(true);
		when(repositoryUsuario.existsById(1L)).thenReturn(true);
		when(repositoryReclamacion.existsByObjetoIdAndUsuarioId(1L, 1L)).thenReturn(true);

		EntityUsuario usuario = new EntityUsuario();
		usuario.setId(1L);
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario);
		RequestReclamacionCreate request = new RequestReclamacionCreate();
		request.setObjetoId(1L);
		request.setUsuarioId(2L);
		request.setMensaje("Mensaje");

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.create(request, jwt));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	@Test
	void createNotClaimableObjectThrowsConflict() {
		EntityObjeto objeto = new EntityObjeto();
		objeto.setId(1L);
		objeto.setEstado(EnumEstadoObjeto.RECLAMADO);

		when(repositoryObjeto.existsById(1L)).thenReturn(true);
		when(repositoryUsuario.existsById(1L)).thenReturn(true);
		when(repositoryReclamacion.existsByObjetoIdAndUsuarioId(1L, 1L)).thenReturn(false);
		when(repositoryObjeto.findById(1L)).thenReturn(Optional.of(objeto));

		EntityUsuario usuario = new EntityUsuario();
		usuario.setId(1L);
		when(businessUsuario.getOrCreateFromJwt(jwt)).thenReturn(usuario);
		RequestReclamacionCreate request = new RequestReclamacionCreate();
		request.setObjetoId(1L);
		request.setUsuarioId(1L);
		request.setMensaje("Mensaje");

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.create(request, jwt));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	@Test
	void resolverAlreadyResolvedThrowsConflict() {
		EntityReclamacion entity = new EntityReclamacion();
		entity.setId(1L);
		entity.setEstado(EnumEstadoReclamacion.APROBADA);
		when(repositoryReclamacion.findById(1L)).thenReturn(Optional.of(entity));

		RequestReclamacionResolver request = new RequestReclamacionResolver();
		request.setEstado(EnumEstadoReclamacion.RECHAZADA);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.resolver(1L, request));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}
}
