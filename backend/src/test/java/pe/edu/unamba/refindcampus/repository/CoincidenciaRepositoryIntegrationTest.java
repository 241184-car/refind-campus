package pe.edu.unamba.refindcampus.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

	@Test
	void findAllByFiltersPaginadoCuentaElTotalYOrdena() {
		for (int i = 1; i <= 3; i++) {
			EntityCoincidencia coincidencia = new EntityCoincidencia();
			coincidencia.setObjetoPerdidoId((long) i);
			coincidencia.setObjetoEncontradoId((long) i + 10);
			coincidencia.setPuntaje(new BigDecimal("1" + i + ".00"));
			coincidencia.setEstado(EnumEstadoCoincidencia.SUGERIDA);
			coincidencia.setFechaDeteccion(LocalDateTime.now().plusMinutes(i));
			repositoryCoincidencia.save(coincidencia);
		}

		Page<EntityCoincidencia> page = repositoryCoincidencia.findAllByFilters(EnumEstadoCoincidencia.SUGERIDA, null,
				null, PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "puntaje")));

		assertThat(page.getTotalElements()).isEqualTo(3);
		assertThat(page.getContent()).hasSize(2);
		assertThat(page.getContent().get(0).getPuntaje()).isEqualByComparingTo("13.00");
	}
}
