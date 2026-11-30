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

import pe.edu.unamba.refindcampus.business.BusinessUsuario;
import pe.edu.unamba.refindcampus.dto.response.ResponseUsuario;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

	@Mock
	private BusinessUsuario businessUsuario;

	@InjectMocks
	private UsuarioController usuarioController;

	@Test
	void getAllReturnsOk() {
		when(businessUsuario.getAll(null, null)).thenReturn(List.of());
		assertEquals(HttpStatus.OK, usuarioController.getAll(null, null).getStatusCode());
	}

	@Test
	void getByIdReturnsCreatedStatusMapping() {
		EntityUsuario entity = new EntityUsuario();
		entity.setId(1L);
		entity.setNombre("Ana");
		entity.setApellido("Quispe");
		entity.setEmail("ana@test.com");
		entity.setKeycloakId("kc-1");
		entity.setRol(pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario.ESTUDIANTE);
		entity.setEstado(pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario.ACTIVO);
		when(businessUsuario.getById(1L)).thenReturn(entity);
		ResponseUsuario body = usuarioController.getById(1L).getBody();
		assertEquals("Ana", body.getNombre());
		assertEquals(HttpStatus.OK, usuarioController.getById(1L).getStatusCode());
	}
}
