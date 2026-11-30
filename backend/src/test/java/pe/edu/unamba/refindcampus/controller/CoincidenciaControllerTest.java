package pe.edu.unamba.refindcampus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import pe.edu.unamba.refindcampus.business.BusinessCoincidencia;
import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;

@ExtendWith(MockitoExtension.class)
class CoincidenciaControllerTest {

	@Mock
	private BusinessCoincidencia businessCoincidencia;

	@InjectMocks
	private CoincidenciaController coincidenciaController;

	@Test
	void getAllReturnsOk() {
		when(businessCoincidencia.getAll(null, null, null)).thenReturn(List.of());
		assertEquals(HttpStatus.OK, coincidenciaController.getAll(null, null, null).getStatusCode());
	}

	@Test
	void getByIdReturnsOk() {
		EntityCoincidencia entity = new EntityCoincidencia();
		entity.setId(1L);
		entity.setObjetoPerdidoId(1L);
		entity.setObjetoEncontradoId(2L);
		when(businessCoincidencia.getById(1L)).thenReturn(entity);
		assertEquals(HttpStatus.OK, coincidenciaController.getById(1L).getStatusCode());
	}
}
