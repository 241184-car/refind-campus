package pe.edu.unamba.refindcampus.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.properties.hibernate.hbm2ddl.auto=create-drop"
})
class UsuarioRepositoryIntegrationTest {

	@Autowired
	private RepositoryUsuario repositoryUsuario;

	@Test
	void findAllByFiltersFiltersByRolAndEstado() {
		EntityUsuario user = new EntityUsuario();
		user.setKeycloakId("kc-1");
		user.setNombre("Ana");
		user.setApellido("Quispe");
		user.setEmail("ana@test.com");
		user.setRol(EnumRolUsuario.ESTUDIANTE);
		user.setEstado(EnumEstadoUsuario.ACTIVO);
		user.setFechaRegistro(LocalDateTime.now());
		user.setFechaActualizacion(LocalDateTime.now());

		repositoryUsuario.save(user);

		assertThat(repositoryUsuario.findAllByFilters(EnumRolUsuario.ESTUDIANTE, EnumEstadoUsuario.ACTIVO)).hasSize(1);
		assertThat(repositoryUsuario.existsByEmail("ana@test.com")).isTrue();
		assertThat(repositoryUsuario.findByKeycloakId("kc-1")).isPresent();
	}
}
