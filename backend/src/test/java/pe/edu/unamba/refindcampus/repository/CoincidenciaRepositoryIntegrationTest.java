package pe.edu.unamba.refindcampus.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.properties.hibernate.hbm2ddl.auto=create-drop"
})
class CoincidenciaRepositoryIntegrationTest {

	@Autowired
	private RepositoryCoincidencia repositoryCoincidencia;

	@Test
	void findAllByFiltersAndUniqueConstraint() {
		EntityCoincidencia coincidencia = new EntityCoincidencia();
		coincidencia.setObjetoPerdidoId(1L);
		coincidencia.setObjetoEncontradoId(2L);
		coincidencia.setPuntaje(new BigDecimal("10.00"));
		coincidencia.setEstado(EnumEstadoCoincidencia.SUGERIDA);
		coincidencia.setFechaDeteccion(LocalDateTime.now());

		repositoryCoincidencia.save(coincidencia);

		assertThat(repositoryCoincidencia.findAllByFilters(EnumEstadoCoincidencia.SUGERIDA, 1L, null)).hasSize(1);
		assertThat(repositoryCoincidencia.existsByObjetoPerdidoIdAndObjetoEncontradoId(1L, 2L)).isTrue();
	}
}
