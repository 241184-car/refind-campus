package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionResolver;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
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

	@InjectMocks
	private BusinessReclamacion businessReclamacion;

	@Test
	void createDuplicateThrowsConflict() {
		when(repositoryObjeto.existsById(1L)).thenReturn(true);
		when(repositoryUsuario.existsById(1L)).thenReturn(true);
		when(repositoryReclamacion.existsByObjetoIdAndUsuarioId(1L, 1L)).thenReturn(true);

		RequestReclamacionCreate request = new RequestReclamacionCreate();
		request.setObjetoId(1L);
		request.setUsuarioId(1L);
		request.setMensaje("Mensaje");

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.create(request));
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

		RequestReclamacionCreate request = new RequestReclamacionCreate();
		request.setObjetoId(1L);
		request.setUsuarioId(1L);
		request.setMensaje("Mensaje");

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessReclamacion.create(request));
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
