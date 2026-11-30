package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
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
import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryCoincidencia;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@ExtendWith(MockitoExtension.class)
class BusinessCoincidenciaTest {

	@Mock
	private RepositoryCoincidencia repositoryCoincidencia;

	@Mock
	private RepositoryObjeto repositoryObjeto;

	@InjectMocks
	private BusinessCoincidencia businessCoincidencia;

	@Test
	void createWithSameObjectThrowsBadRequest() {
		RequestCoincidenciaCreate request = new RequestCoincidenciaCreate();
		request.setObjetoPerdidoId(1L);
		request.setObjetoEncontradoId(1L);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.create(request));
		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
	}

	@Test
	void createWithWrongLostTypeThrowsBadRequest() {
		EntityObjeto perdido = new EntityObjeto();
		perdido.setId(1L);
		perdido.setTipo(EnumTipoObjeto.ENCONTRADO);
		EntityObjeto encontrado = new EntityObjeto();
		encontrado.setId(2L);
		encontrado.setTipo(EnumTipoObjeto.ENCONTRADO);

		when(repositoryCoincidencia.existsByObjetoPerdidoIdAndObjetoEncontradoId(1L, 2L)).thenReturn(false);
		when(repositoryObjeto.findById(1L)).thenReturn(Optional.of(perdido));
		when(repositoryObjeto.findById(2L)).thenReturn(Optional.of(encontrado));

		RequestCoincidenciaCreate request = new RequestCoincidenciaCreate();
		request.setObjetoPerdidoId(1L);
		request.setObjetoEncontradoId(2L);
		request.setPuntaje(new BigDecimal("10.00"));

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.create(request));
		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
	}

	@Test
	void updateEstadoInvalidTransitionThrowsConflict() {
		EntityCoincidencia entity = new EntityCoincidencia();
		entity.setId(1L);
		entity.setEstado(EnumEstadoCoincidencia.CONFIRMADA);
		when(repositoryCoincidencia.findById(1L)).thenReturn(Optional.of(entity));

		RequestCoincidenciaEstadoPatch request = new RequestCoincidenciaEstadoPatch();
		request.setEstado(EnumEstadoCoincidencia.SUGERIDA);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessCoincidencia.updateEstado(1L, request));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}
}
