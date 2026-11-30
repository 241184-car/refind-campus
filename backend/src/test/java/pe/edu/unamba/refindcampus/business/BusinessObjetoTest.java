package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestObjetoCreate;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.dto.notification.ObjetoPerdidoNotificacion;
import pe.edu.unamba.refindcampus.event.ObjetoPerdidoCreadoEvent;
import pe.edu.unamba.refindcampus.repository.RepositoryCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@ExtendWith(MockitoExtension.class)
class BusinessObjetoTest {

	@Mock
	private RepositoryObjeto repositoryObjeto;

	@Mock
	private RepositoryCategoria repositoryCategoria;

	@Mock
	private RepositoryUsuario repositoryUsuario;

	@Mock
	private ApplicationEventPublisher eventPublisher;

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
		request.setUsuarioId(1L);
		request.setFechaEvento(java.time.LocalDateTime.now());
		request.setLugar("Lugar");
		request.setEstado(EnumEstadoObjeto.REGISTRADO);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessObjeto.create(request));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void createWithUnknownUserThrowsNotFound() {
		when(repositoryCategoria.existsById(1L)).thenReturn(true);
		when(repositoryUsuario.existsById(99L)).thenReturn(false);

		RequestObjetoCreate request = new RequestObjetoCreate();
		request.setTitulo("Objeto");
		request.setDescripcion("Descripcion");
		request.setTipo(EnumTipoObjeto.PERDIDO);
		request.setCategoriaId(1L);
		request.setUsuarioId(99L);
		request.setFechaEvento(java.time.LocalDateTime.now());
		request.setLugar("Lugar");

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessObjeto.create(request));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void createPerdidoPublishesNotificationEvent() {
		when(repositoryCategoria.existsById(1L)).thenReturn(true);
		when(repositoryUsuario.existsById(1L)).thenReturn(true);

		EntityObjeto saved = new EntityObjeto();
		saved.setId(10L);
		saved.setTipo(EnumTipoObjeto.PERDIDO);
		when(repositoryObjeto.save(any())).thenReturn(saved);

		RequestObjetoCreate request = new RequestObjetoCreate();
		request.setTitulo("Objeto");
		request.setDescripcion("Descripcion");
		request.setTipo(EnumTipoObjeto.PERDIDO);
		request.setCategoriaId(1L);
		request.setUsuarioId(1L);
		request.setFechaEvento(java.time.LocalDateTime.now());
		request.setLugar("Lugar");

		EntityObjeto result = businessObjeto.create(request);

		assertEquals(10L, result.getId());
		verify(eventPublisher).publishEvent(new ObjetoPerdidoCreadoEvent(ObjetoPerdidoNotificacion.from(saved)));
	}

	@Test
	void createEncontradoDoesNotPublishNotificationEvent() {
		when(repositoryCategoria.existsById(1L)).thenReturn(true);
		when(repositoryUsuario.existsById(1L)).thenReturn(true);

		EntityObjeto saved = new EntityObjeto();
		saved.setId(11L);
		saved.setTipo(EnumTipoObjeto.ENCONTRADO);
		when(repositoryObjeto.save(any())).thenReturn(saved);

		RequestObjetoCreate request = new RequestObjetoCreate();
		request.setTitulo("Objeto");
		request.setDescripcion("Descripcion");
		request.setTipo(EnumTipoObjeto.ENCONTRADO);
		request.setCategoriaId(1L);
		request.setUsuarioId(1L);
		request.setFechaEvento(java.time.LocalDateTime.now());
		request.setLugar("Lugar");

		businessObjeto.create(request);

		verify(eventPublisher, never()).publishEvent(any());
	}
}
